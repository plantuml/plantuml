# PlantUML CI/CD Workflow Documentation

This document describes the GitHub Actions CI/CD pipeline defined in `ci.yml` and its
integration with `build.gradle.kts`.

---

## Table of Contents

1. [Overview](#overview)
2. [Workflow Triggers](#workflow-triggers)
3. [Build Info Injection](#build-info-injection)
4. [Jobs Architecture](#jobs-architecture)
5. [Job Descriptions](#job-descriptions)
6. [Gradle Tasks Reference](#gradle-tasks-reference)
7. [Artifacts Produced](#artifacts-produced)
8. [Release Process](#release-process)
9. [Secrets Required](#secrets-required)

---

## Overview

The CI workflow builds, tests, and optionally releases PlantUML. It produces multiple
artifact types including Java JARs (with various licenses) and a JavaScript version
compiled via TeaVM. PDF output is built into the main JAR since the migration from
Batik to OpenPDF (see `src/main/java/net/sourceforge/plantuml/openpdf/readme.md`).

Two workflows share the work:

- `ci.yml` (**CI**): `master`, pull requests to `master`, release tags. Everything this
  document describes.
- `ci-other.yml` (**CI (other branch)**): a push to any other branch. Super-Linter, the
  Ant build in Java 8, the Gradle tests (`-Pfast`) and javadoc, the Vega tests on the
  TeaVM engines. No artifact is published.

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                         PlantUML CI/CD Pipeline (ci.yml)                        │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│   TRIGGERS: push (master) | pull_request (master) | tag create | dispatch       │
│                                                                                 │
│   Started at once, in parallel:                                                 │
│                                                                                 │
│   ┌──────────┐ ┌─────────────────┐ ┌──────────────────┐ ┌───────────────────┐   │
│   │   jdk8   │ │ workflow_config │ │   vega_engines   │ │create_c_executable│   │
│   │   Ant    │ │ (release type)  │ │ js | wasm | c    │ │  (master only)    │   │
│   │  Java 8  │ └────────┬────────┘ │ (not blocking)   │ │ generate_c ──►    │   │
│   └────┬─────┘          │          └──────────────────┘ │ 5 native builds   │   │
│        │       ┌────────┴──────────────┐                └─────────┬─────────┘   │
│        │       ▼                       ▼                          │             │
│        │ ┌─────────────┐      ┌─────────────────┐                 │             │
│        │ │ test_linux  │      │ build_artifacts │                 │             │
│        │ │ Gradle test │      │ JARs, javadoc,  │                 │             │
│        │ │   Java 21   │      │ TeaVM JS        │                 │             │
│        │ └──────┬──────┘      └───────┬─────────┘                 │             │
│        │        │           ┌─────────┴────────┐                  │             │
│        │        │           ▼                  │                  │             │
│        │        │   ┌────────────────┐         │                  │             │
│        ├────────┼──►│ deploy_site_to │         │                  │             │
│        │        │   │   _gh_page     │         │                  │             │
│        │        │   └────────────────┘         │                  │             │
│        ▼        ▼                              ▼                  ▼             │
│   ┌───────────────────────────────────────────────────────────────────────┐     │
│   │  upload  (snapshot or release: GitHub release, Maven Central)         │     │
│   └──────────────────────────────┬────────────────────────────────────────┘     │
│                    ┌─────────────┴──────────────┐                               │
│                    ▼                            ▼                               │
│   ┌────────────────────────────────┐  ┌────────────────────┐                    │
│   │ docker_build ──► docker_merge  │  │ trigger_plantuml   │                    │
│   │        (release only)          │  │  _eclipse_release  │                    │
│   └────────────────────────────────┘  │   (release only)   │                    │
│                                       └────────────────────┘                    │
│   Release only, from workflow_config: create_native_image_release (feeds        │
│   upload), build_for_sonar                                                      │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## Workflow Triggers

The workflow runs on the following events:

| Event              | Condition                        | Effect                          |
|--------------------|----------------------------------|---------------------------------|
| `push`             | `master` only                    | Build + Test (+ snapshot if authorized) |
| `pull_request`     | to `master`: opened, synchronize, reopened | Build + Test          |
| `create`           | Tag starting with `v*`           | Full release (if authorized)    |
| `workflow_dispatch`| Manual trigger                   | Depends on branch/user          |

`create` cannot be filtered at the trigger level: it also fires for every new branch.
`workflow_config`, `jdk8` and `vega_engines` carry the condition
`github.event_name != 'create' || github.event.ref_type == 'tag'`, and every other job
depends on one of them (or, for `create_c_executable`, runs on `master` only), so the
creation of a branch runs nothing: `ci-other.yml` already tests its pushes.

### Concurrency

A new push to a pull request cancels the run still in progress for its previous push.
Runs on `master` and on tags are never cancelled: a cancelled run could leave a
snapshot or a release half published. In `ci-other.yml`, a new push to a branch cancels
the previous run of that branch.

### Path Filters

The following paths are **ignored** (won't trigger a build):
- `**.md` (Markdown files)
- `docs/**` (Documentation folder)

---

## Build Info Injection

During the build process, compilation metadata is injected into `CompilationInfo.java`
to enable runtime version identification. This allows `java -jar plantuml.jar -version`
to display the exact build details.

### Source File

**Location:** `src/main/java/net/sourceforge/plantuml/version/CompilationInfo.java`

```java
package net.sourceforge.plantuml.version;

public class CompilationInfo {
    public static final String VERSION = "$version$";
    public static final String COMMIT = "$git.commit.id$";
    public static final long COMPILE_TIMESTAMP = 000L;
}
```

### Injection Process

Injection is done by the root task `patchCompilationInfo` (see `build.gradle.kts`),
which **patches `src/main/java/.../CompilationInfo.java` in place**:

```
generateGitProperties          (gradle-git-properties plugin)
        │  build/.../git.properties (git.commit.id.abbrev, ...)
        ▼
patchCompilationInfo           (Ant <replace> in src/main/java)
        │  $version$          → version from gradle.properties
        │  $git.commit.id$    → abbreviated commit hash
        │  COMPILE_TIMESTAMP = 000L → current epoch millis
        ▼
gradle build                   (compiles the patched sources)
```

This task is intentionally **not** wired to `compileJava`: the main source set
stays plain `src/main/java`, which keeps IDEs happy. CI calls it explicitly before
the build (`ci.yml`, `teavm-c.yml`):

```bash
gradle patchCompilationInfo
gradle clean build ...
```

Consequences:
- local builds keep the placeholder values (`$version$`, `$git.commit.id$`, `0L`);
- after running it locally, the working tree contains a modified
  `CompilationInfo.java`: restore it with `git restore`.

### Result at Runtime

After compilation, running `java -jar plantuml.jar -version` displays:

```
PlantUML version 1.2024.8 (Mon Jan 15 14:30:00 CET 2024)
(GPL source distribution)

Build Version: 1.2024.8       ← from gradle.properties
Git Commit: a1b2c3d           ← from git rev-parse --short HEAD
Compile Time: Mon Jan 15 ...  ← from System.currentTimeMillis()

Java Runtime: OpenJDK Runtime Environment
JVM: OpenJDK 64-Bit Server VM
...
```

### License Variants

The license subprojects (`license-variants/plantuml-*`, see
[`license-variants/README.md`](../../license-variants/README.md)) do not have
their own injection step. Their `syncSources` task copies the root
`src/main/java`, which in CI has **already been patched** by
`patchCompilationInfo`, before SJPP rewrites the license headers:

```
src/main/java/  (patched in place by patchCompilationInfo in CI)
       │
       ├──────────────────────────────┐
       ▼                              ▼
root compileJava               syncSources          (each license variant)
                                      │  build/sources/sjpp/java/
                                      ▼
                               preprocessLicenceAntTask  (SJPP, __<ID>__ + license header)
                                      │  build/generated/sjpp/
                                      ▼
                               compileJava
```

So all variants built in the same CI run carry the same version, commit and
timestamp as the GPL artifact.

---

## Jobs Architecture

### Dependency Graph

```
 Started at once (no `needs`):

   jdk8            workflow_config            vega_engines        create_c_executable
   (no deps)       Outputs:                   (no deps)           (no deps, master only)
     │             • do_release                                          │
     │             • do_snapshot_release                                 │
     │             • do_javadoc                                          │
     │             • do_test_linux                                       │
     │                    │                                              │
     │   ┌────────────────┼──────────────────┬─────────────────────┐     │
     │   ▼                ▼                  ▼                     ▼     │
     │ test_linux   build_artifacts   create_native_image   build_for_sonar
     │   │                │           _release (release)    (release)    │
     │   │                │                  │                           │
     ├───┼───────────────►├──► deploy_site_to_gh_page (if do_javadoc)    │
     │   │                │                  │                           │
     ▼   ▼                ▼                  ▼                           ▼
   ┌───────────────────────────────────────────────────────────────────────┐
   │ upload                                                                │
   │ needs: workflow_config, build_artifacts, test_linux, jdk8,            │
   │        create_c_executable, create_native_image_release               │
   │ if: !cancelled() && build_artifacts, jdk8 and test_linux succeeded    │
   │     && (snapshot || (release && native images succeeded))             │
   └───────────────────────────────┬───────────────────────────────────────┘
                     ┌─────────────┴──────────────────┐
                     ▼                                ▼
            docker_build (amd64, arm64)     trigger_plantuml_eclipse_release
                     │                      needs: upload, build_artifacts
                     ▼                      if: release && upload succeeded
               docker_merge
            if: release && upload succeeded
```

`create_c_executable` is skipped on a tag and `create_native_image_release` on a
snapshot, so one of them is always skipped. By default that would skip `upload` too:
`!cancelled()` overrides it, and the condition then checks explicitly every job whose
success matters. A failed C build does not block the snapshot (the missing executables
are simply not attached), failed tests do.

### Critical Path

On a snapshot, the longest chain is `create_c_executable` (`generate_c`, then the five
native builds, macOS being the slowest) followed by `upload`, about 9 minutes;
`test_linux` and `build_artifacts` take about 5 minutes each, in parallel. This is why
the jobs that need nothing from `workflow_config` do not wait for it, and why
`generate_c` does nothing but generate and check the C sources.

### Execution Matrix

```
┌────────────────────────────────────────────────────────────────────────────────────┐
│                              Job Execution by Trigger                              │
├──────────────────────┬──────────┬─────────────┬─────────────┬──────────────────────┤
│        Job           │  Push    │ Pull Request│ Tag (v*)    │ Push / manual        │
│                      │ (master) │ (to master) │ by author   │ (master) by author   │
├──────────────────────┼──────────┼─────────────┼─────────────┼──────────────────────┤
│ jdk8                 │    ✓     │      ✓      │      ✓      │         ✓            │
│ workflow_config      │    ✓     │      ✓      │      ✓      │         ✓            │
│ test_linux           │    ✓     │      ✓      │      ✓      │         ✓            │
│ build_artifacts      │    ✓     │      ✓      │      ✓      │         ✓            │
│ vega_engines         │    ✓     │      ✓      │      ✓      │         ✓            │
│ create_c_executable  │    ✓     │      ✗      │      ✗      │         ✓            │
├──────────────────────┼──────────┼─────────────┼─────────────┼──────────────────────┤
│ deploy_site_gh_page  │    ✗     │      ✗      │      ✓      │         ✓            │
│ upload               │    ✗     │      ✗      │      ✓      │         ✓ (snapshot) │
│ create_native_image  │    ✗     │      ✗      │      ✓      │         ✗            │
│ build_for_sonar      │    ✗     │      ✗      │      ✓      │         ✗            │
│ docker_build / merge │    ✗     │      ✗      │      ✓      │         ✗            │
│ trigger_eclipse      │    ✗     │      ✗      │      ✓      │         ✗            │
├──────────────────────┼──────────┼─────────────┼─────────────┼──────────────────────┤
│ ARTIFACTS UPLOADED   │    ✓     │      ✓      │      ✓      │         ✓            │
│ (plantuml-jar,       │  always  │   always    │   always    │       always         │
│  js-plantuml-zip)    │          │             │             │                      │
└──────────────────────┴──────────┴─────────────┴─────────────┴──────────────────────┘

Legend:  ✓ = Runs    ✗ = Skipped    author = arnaudroques or The-Lum
         (a push to master by anyone else runs the first block only)
```

---

## Job Descriptions

### 1. `jdk8` - Legacy Java 8 Build

**Purpose:** Ensures PlantUML remains compatible with Java 8 using the Ant build system.

```
┌─────────────────────────────────────────────────────────────────┐
│                         jdk8 Job                                │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────────┐     ┌──────────────┐    ┌──────────────────┐  │
│  │   Checkout   │───▶│  Setup JDK 8 │───▶│  Install Ant     │  │
│  └──────────────┘     │  (Temurin)   │    │  (if needed)     │  │
│                       └──────────────┘    └────────┬─────────┘  │
│                                                    │            │
│                                                    ▼            │
│  ┌──────────────────┐     ┌──────────────┐    ┌──────────────┐  │
│  │  Upload artifact │◀───│ Check version│◀───│  Ant build   │  │
│  │ plantuml-jdk8-jar│     │ (exit code   │    │  ant -noinput│  │
│  └──────────────────┘     │  must be 16) │    └──────────────┘  │
│                           └──────────────┘                      │
│                                 │                               │
│                                 ▼                               │
│                      ┌──────────────────────┐                   │
│                      │  Sample diagram test │                   │
│                      │  (ASCII output)      │                   │
│                      └──────────────────────┘                   │
│                                                                 │
│  Build tool: Ant (build.xml)                                    │
│  Java version: 8                                                │
│  Output: plantuml.jar                                           │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Artifact:** `plantuml-jdk8-jar` (retained 30 days)

---

### 2. `workflow_config` - Configuration & Decision Making

**Purpose:** Analyzes the trigger context and determines what actions to take.

```
┌───────────────────────────────────────────────────────────────────────────────┐
│                           workflow_config Job                                 │
├───────────────────────────────────────────────────────────────────────────────┤
│                                                                               │
│  Input Variables:                                                             │
│  ┌─────────────────────────────────────────────────────────────────────────┐  │
│  │  GITHUB_EVENT_NAME  │  REF_TYPE  │  REF  │  ACTOR  │  REPOSITORY_OWNER  │  │
│  └─────────────────────────────────────────────────────────────────────────┘  │
│                                         │                                     │
│                                         ▼                                     │
│  ┌─────────────────────────────────────────────────────────────────────────┐  │
│  │                         Decision Logic                                  │  │
│  │                                                                         │  │
│  │   IF event=create AND ref_type=tag AND ref=v* AND actor=authorized      │  │
│  │      ──► do_release=true, do_javadoc=true                               │  │
│  │                                                                         │  │
│  │   ELIF event=push|dispatch AND ref=master AND actor=authorized          │  │
│  │      ──► do_snapshot_release=true                                       │  │
│  │                                                                         │  │
│  │   ELSE                                                                  │  │
│  │      ──► No release, do_javadoc=false                                   │  │
│  │                                                                         │  │
│  └─────────────────────────────────────────────────────────────────────────┘  │
│                                         │                                     │
│                                         ▼                                     │
│  Output Variables:                                                            │
│  ┌─────────────────────────────────────────────────────────────────────────┐  │
│  │  do_release          │ true/false  │ Trigger full release               │  │
│  │  do_snapshot_release │ true/false  │ Trigger snapshot release           │  │
│  │  do_javadoc          │ true/false  │ Deploy Javadoc to GitHub Pages     │  │
│  │  do_test_linux       │ true        │ Always run Linux tests             │  │
│  │  do_test_windows     │ false       │ Windows tests disabled             │  │
│  └─────────────────────────────────────────────────────────────────────────┘  │
│                                                                               │
│  Authorized actors: arnaudroques, The-Lum, or repository owner (for forks)    │
│                                                                               │
└───────────────────────────────────────────────────────────────────────────────┘
```

---

### 3. `test_linux` - Test Suite Execution

**Purpose:** Runs the full test suite (JUnit and the Vega tests) on Linux with Java 21.

```
┌─────────────────────────────────────────────────────────────────┐
│                       test_linux Job                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Condition: do_test_linux == 'true' (always)                    │
│  Matrix:  java_version: [21]                                    │
│           os: [ubuntu-latest]                                   │
│                                                                 │
│  ┌──────────────┐     ┌──────────────┐    ┌───────────────────┐ │
│  │   Checkout   │───▶│ Setup JDK 21 │───▶│   gradle test     │ │
│  └──────────────┘     │ + setup-     │    │   --no-daemon -i  │ │
│                       │   gradle     │    └────────┬──────────┘ │
│                       └──────────────┘             │            │
│                                                    ▼            │
│                                      ┌────────────────────────┐ │
│                                      │ Test summary, upload   │ │
│                                      │ of the test reports    │ │
│                                      │ and vega.json (even    │ │
│                                      │ when the tests fail)   │ │
│                                      └────────────────────────┘ │
│                                                                 │
│  Gradle tasks: test (compiles as needed)                        │
│  Output: build/reports/tests/                                   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

No javadoc step: `build_artifacts` builds the javadoc JAR, and the `javadoc` task fails
on any warning (`-Werror`, see `build.gradle.kts`). The matrix has a single entry, kept
so that the name of the check (`test_linux (21, ubuntu-latest)`) does not change.

**Artifacts:** `{run_number}-ubuntu-latest-java-21-test-reports`, `vega-results`

---

### 4. `build_artifacts` - Main Build Job

**Purpose:** Builds all distribution artifacts using Gradle.

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                            build_artifacts Job                                  │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│  ┌──────────────┐     ┌──────────────┐    ┌─────────────────────────────────┐   │
│  │   Checkout   │───▶│ Setup JDK 21 │───▶│         gradle clean build      │   │
│  └──────────────┘     │  + cache     │    │       :plantuml-js:jsZip        │   │
│                       └──────────────┘    │  generateMetadataFileFor...     │   │
│                                           │  generatePomFileFor...          │   │
│                                           │              -x test            │   │
│                                           └───────────────┬─────────────────┘   │
│                                                           │                     │
│                                                           ▼                     │
│  ┌───────────────────────────────────────────────────────────────────────────┐  │
│  │                    Artifacts Generated (build/libs/)                      │  │
│  ├───────────────────────────────────────────────────────────────────────────┤  │
│  │                                                                           │  │
│  │   plantuml-{version}.jar .............. Main JAR (includes OpenPDF        │  │
│  │                                         for PDF output)                   │  │
│  │   plantuml-{version}-javadoc.jar ...... Javadoc JAR                       │  │
│  │   plantuml-{version}-sources.jar ...... Source code JAR                   │  │
│  │   js-plantuml-{version}.zip ........... TeaVM JavaScript version          │  │
│  │                                                                           │  │
│  │   plantuml-{license}/build/libs/ ...... License-specific JARs             │  │
│  │     (asl, bsd, epl, lgpl, mit, gplv2)                                     │  │
│  │                                                                           │  │
│  └───────────────────────────────────────────────────────────────────────────┘  │
│                                          │                                      │
│                    ┌─────────────────────┼─────────────────────┐                │
│                    │                     │                     │                │
│                    ▼                     ▼                     ▼                │
│  ┌──────────────────────┐  ┌───────────────────┐  ┌─────────────────────────┐   │
│  │   Sign artifacts     │  │   Cache libs      │  │   Upload artifacts      │   │
│  │   (if signing key    │  │   for later jobs  │  │   (ALWAYS)              │   │
│  │    available)        │  │                   │  │                         │   │
│  │                      │  │   key: libs-{id}  │  │  • plantuml-jar         │   │
│  │   signMavenPub...    │  │                   │  │    (main JAR only)      │   │
│  └──────────────────────┘  └───────────────────┘  │                         │   │
│                                                   │  • js-plantuml-zip      │   │
│                                                   │    (TeaVM JS version)   │   │
│                                                   └─────────────────────────┘   │
│                                                                                 │
│  Output: release_version (from gradle.properties)                               │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

**Artifacts (always uploaded, 30 days retention):**
- `plantuml-jar` - Main JAR (excludes -javadoc and -sources variants)
- `js-plantuml-zip` - JavaScript version for browser use

---

### 5. `deploy_site_to_gh_page` - Documentation Deployment

**Purpose:** Builds and deploys the project documentation site to GitHub Pages.

```
┌─────────────────────────────────────────────────────────────────┐
│                   deploy_site_to_gh_page Job                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Condition: do_javadoc == 'true' (release or snapshot only)     │
│  Depends on: build_artifacts (js-plantuml-zip), jdk8            │
│                                                                 │
│  ┌──────────────┐     ┌──────────────┐    ┌──────────────────┐  │
│  │   Checkout   │───▶│ Setup JDK 21 │───▶│ unzip js-plantuml│  │
│  └──────────────┘     └──────────────┘    │ gradle           │  │
│                                           │   siteAssemble   │  │
│                                           └────────┬─────────┘  │
│                                                   │             │
│                                                   ▼             │
│                                      ┌────────────────────────┐ │
│                                      │  Deploy to GH Pages    │ │
│                                      │  (peaceiris/actions-   │ │
│                                      │   gh-pages@v4)         │ │
│                                      │                        │ │
│                                      │  publish_dir:          │ │
│                                      │    ./build/site        │ │
│                                      └────────────────────────┘ │
│                                                                 │
│  Site contents (from gradle 'siteAssemble' task):               │
│  ├── index.html ........... Project overview                    │
│  ├── javadoc/ ............. API documentation                   │
│  ├── tests/ ............... Test reports                        │
│  ├── jacoco/ .............. Code coverage                       │
│  ├── jdepend/ ............. Package dependencies                │
│  └── js-plantuml/ ......... JavaScript demo                     │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### 6. `upload` - Release Artifacts Upload

**Purpose:** Uploads complete artifacts and publishes to Maven Central (release/snapshot only).

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                              upload Job                                        │
├────────────────────────────────────────────────────────────────────────────────┤
│                                                                                │
│  Condition: !cancelled() AND build_artifacts, jdk8, test_linux succeeded       │
│             AND (do_snapshot_release == 'true'                                 │
│                  OR (do_release == 'true' AND native images succeeded))        │
│  Depends on: workflow_config, build_artifacts, test_linux, jdk8,               │
│              create_c_executable, create_native_image_release                  │
│                                                                                │
│  Downloads: plantuml-jdk8-jar; the C executables (snapshot, a missing one is   │
│             skipped); the GraalVM native images (release)                      │
│                                                                                │
│  ┌──────────────────────────────────────────────────────────────────────────┐  │
│  │                        Restore cached libs                               │  │
│  │                        (from build_artifacts job)                        │  │
│  └──────────────────────────────────────────────────────────────────────────┘  │
│                                         │                                      │
│                                         ▼                                      │
│  ┌──────────────────────────────────────────────────────────────────────────┐  │
│  │                    Upload all artifacts to GitHub                        │  │
│  │                    Name: {run_number}-artifacts                          │  │
│  │                                                                          │  │
│  │    • build/libs/* (all JARs and ZIPs)                                    │  │
│  │    • build/publications/maven/* (POM files)                              │  │
│  │    • plantuml-{license}/build/libs (license variants)                    │  │
│  └──────────────────────────────────────────────────────────────────────────┘  │
│                                         │                                      │
│                    ┌────────────────────┴────────────────────┐                 │
│                    │                                         │                 │
│                    ▼                                         ▼                 │
│  ┌─────────────────────────────────┐      ┌─────────────────────────────────┐  │
│  │      SNAPSHOT Release           │      │         FULL Release            │  │
│  │   (do_snapshot_release=true)    │      │      (do_release=true)          │  │
│  │                                 │      │                                 │  │
│  │  • Run release-snapshot.sh      │      │  • Run release.sh               │  │
│  │  • Publish to Maven Snapshots   │      │  • gradle publish               │  │
│  │                                 │      │  • Push to OSSRH/Central        │  │
│  └─────────────────────────────────┘      └─────────────────────────────────┘  │
│                                                                                │
└────────────────────────────────────────────────────────────────────────────────┘
```

---

### 7. `docker_build` and `docker_merge` - Docker Image Publishing

**Purpose:** Builds and pushes multi-architecture Docker images (release only).

```
┌───────────────────────────────────────────────────────────────┐
│                docker_build / docker_merge Jobs               │
├───────────────────────────────────────────────────────────────┤
│                                                               │
│  Condition: !cancelled() AND do_release == 'true'             │
│             AND upload succeeded                              │
│  Depends on: workflow_config, upload, test_linux              │
│                                                               │
│  docker_build: one native runner per architecture (no QEMU)   │
│    • linux/amd64 on ubuntu-latest                             │
│    • linux/arm64 on ubuntu-24.04-arm                          │
│    Each image is pushed by digest only, the digest uploaded   │
│    as an artifact (digests-linux-amd64, digests-linux-arm64). │
│                               │                               │
│                               ▼                               │
│  docker_merge: one multi-arch manifest list per registry      │
│    • docker.io/plantuml/plantuml                              │
│    • ghcr.io/plantuml/plantuml                                │
│                                                               │
│  Tags:                                                        │
│    • {version} (e.g., 1.2024.1)                               │
│    • {major}.{minor} (e.g., 1.2024)                           │
│    • {major} (e.g., 1)                                        │
│    • sha-{commit}                                             │
│                                                               │
└───────────────────────────────────────────────────────────────┘
```

---

### 8. `trigger_plantuml_eclipse_release` - Eclipse Plugin Update

**Purpose:** Triggers the PlantUML Eclipse plugin repository to update (release only).

```
┌─────────────────────────────────────────────────────────────────┐
│               trigger_plantuml_eclipse_release Job              │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Condition: do_release == 'true'                                │
│  Depends on: workflow_config, upload, build_artifacts           │
│                                                                 │
│  Uses: .github/workflows/trigger-plantuml-eclipse-release.yml   │
│                                                                 │
│  Inputs:                                                        │
│    • release-version: from build_artifacts                      │
│    • git-ref: current ref                                       │
│    • git-commit: current SHA                                    │
│    • snapshot: false for release                                │
│                                                                 │
│  Requires: PLANTUML_ECLIPSE_DISPATCH_TOKEN secret               │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

### 9. `create_c_executable` - Experimental C Executables

**Purpose:** Java to C with TeaVM, then a native executable per system and architecture,
attached to the snapshot. Calls `teavm-c.yml`. Runs on `master` only, without waiting
for `workflow_config`.

- `generate_c`: `patchCompilationInfo`, `:plantuml-c:cGenerate`, a check that the C sources contain
  no coroutine (`tools/teavm-coroutines/check_no_coroutines.py`), then the upload of
  the sources (`teavm-c-sources`). Kept short: the five builds wait for it.
- `build_windows` (x64, arm64, MSVC) and `build_unix` (Linux x64 and arm64 on Ubuntu
  22.04 for an old glibc, macOS arm64): build, smoke tests, upload of
  `plantuml-{os}-{arch}`.

There is no coroutine check of the JavaScript engines here: TeaVM 0.17 disables async
support by default (`asyncEnabled`, never set by PlantUML), so the compiler itself fails
on any reachable `@Async` method (see `tools/teavm-coroutines/README.md`).

### 10. `vega_engines` - Vega on the TeaVM Engines

**Purpose:** The Vega tests on the JavaScript, Wasm GC and C engines, one job per engine,
in parallel. Calls `vega-engines.yml` (also called by `ci-other.yml`). Not blocking yet:
a failing engine shows as a failed job but does not fail the workflow, and `upload` does
not wait for it. Artifacts: `vega-engines-{js,wasm,c}`.

### 11. `create_native_image_release` and `build_for_sonar` - Release Only

- `create_native_image_release` calls `native-image-release.yml`: the GraalVM native
  images (`windows-amd64`, `linux-amd64`, `linux-arm64`, `macos-arm64`), which `upload`
  attaches to the release and requires.
- `build_for_sonar` calls `build-for-sonar.yml` (SonarQube analysis), which is
  otherwise also run on its own schedule.

---

## Gradle Tasks Reference

### Mapping: CI Jobs → Gradle Tasks → Outputs

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                      Gradle Tasks Used in CI                                   │
├────────────────────────────────────────────────────────────────────────────────┤
│                                                                                │
│  build_artifacts job:                                                          │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │  gradle clean build :plantuml-js:jsZip generate*Publication -x test     │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
│                                                                                │
│  Task                              │  Output                                   │
│  ───────────────────────────────────────────────────────────────────────────── │
│  clean ........................... │  Removes build/                           │
│  build (includes jar) ............ │  build/libs/plantuml-{ver}.jar            │
│                                    │  build/libs/plantuml-{ver}-sources.jar    │
│                                    │  build/libs/plantuml-{ver}-javadoc.jar    │
│  :plantuml-js:jsZip .............. │  targets/plantuml-js/build/libs/          │
│                                    │    js-plantuml-{ver}.zip                  │
│  generateMetadataFileFor......... │  build/publications/maven/                 │
│  generatePomFileFor.............. │                                            │
│  signMavenPublication ........... │  *.asc signature files                     │
│                                                                                │
│  test_linux job:                                                               │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │  gradle test --no-daemon -i                                             │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
│                                                                                │
│  deploy_site job:                                                              │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │  gradle siteAssemble   (TeaVM JS unzipped from js-plantuml-zip)         │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
│                                                                                │
│  Task                              │  Output                                   │
│  ───────────────────────────────────────────────────────────────────────────── │
│  siteAssemble .................... │  build/site/                              │
│    └── javadoc ................... │    ├── javadoc/                           │
│    └── test ...................... │    ├── tests/                             │
│    └── jacocoTestReport .......... │    ├── jacoco/                            │
│    └── jdepend ................... │    ├── jdepend/                           │
│    └── :plantuml-js:jsBuild ...... │    └── js-plantuml/                       │
│                                                                                │
└────────────────────────────────────────────────────────────────────────────────┘
```

### TeaVM Build Pipeline (targets/plantuml-js/build.gradle.kts)

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           TeaVM JavaScript Generation                           │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│ Source: src/main/java/ is compiled as is by :plantuml-js (TeaVM plugin).        │
│ No preprocessing step: SJPP is not run for TeaVM.                               │
│                                                                                 │
│ ┌──────────────────────┐                                                        │
│ │  generateJavaScript  │  Run TeaVM compiler (plugin task)                      │
│ │                      │  Entry: PlantUMLBrowser                                │
│ │                      │  Output: build/generated/teavm/js/plantuml.js          │
│ └──────────┬───────────┘                                                        │
│            │                                                                    │
│            ▼                                                                    │
│ ┌──────────────────────┐                                                        │
│ │       jsBuild        │  Copy the companion files from targets/plantuml-js     │
│ │                      │  (web/, generated/, stdlib/, vendor/), flat,           │
│ │                      │  next to plantuml.js                                   │
│ └──────────┬───────────┘                                                        │
│            │                                                                    │
│            ▼                                                                    │
│ ┌──────────────────────┐                                                        │
│ │        jsZip         │  Create distributable ZIP                              │
│ │                      │  Output: build/libs/js-plantuml-{ver}.zip              │
│ └──────────────────────┘                                                        │
│                                                                                 │
│ Contents of js-plantuml-{ver}.zip (see targets/plantuml-js/README.md):          │
│   • plantuml.js ............ Compiled JavaScript (the engine)                   │
│   • *.html, main.js ........ Demo pages and scripts, preview/, vendor/          │
│   • themes.js, emoji.js .... Generated by PlantUML itself                       │
│   • <lib>.min.js ........... Stdlib bundles (from plantuml-stdlib)              │
│   • viz-global.js .......... GraphViz library for DOT diagrams                  │
│                                                                                 │
│ Related tasks:                                                                  │
│   • wasmBuild ..... Experimental Wasm GC engine (buildWasmGC), copied next to   │
│                     plantuml.js: plantuml.wasm and its runtime                  │
│   • :plantuml-c:cGenerate  C backend (see targets/plantuml-c/README.md)         │
│   • :plantuml-mit:npmPackage  npm package of the JS engine (MIT flavor)         │
│                                                                                 │
│ EmbeddedResources.java (plantuml/strictuml skins as Base64) is committed in     │
│ src/main/java/net/sourceforge/plantuml/teavm/; it is not rebuilt by Gradle.     │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## Artifacts Produced

### Always Uploaded (Every Build)

| Artifact Name      | Contents                           | Retention |
|--------------------|------------------------------------|-----------|
| `plantuml-jdk8-jar`| plantuml.jar (Java 8, Ant build)   | 30 days   |
| `plantuml-jar`     | plantuml-{ver}.jar (main JAR only) | 30 days   |
| `js-plantuml-zip`  | js-plantuml-{ver}.zip (TeaVM JS)   | 30 days   |
| `{run}-{os}-java-{ver}-test-reports` | Test reports    | default   |
| `vega-results`     | vega.json of the Vega tests        | 30 days   |
| `vega-engines-{js,wasm,c}` | Summary, report and diffs of the TeaVM engines | 30 days |

### Release/Snapshot Only

| Artifact Name         | Contents                                      |
|-----------------------|-----------------------------------------------|
| `{run_number}-artifacts` | All JARs, POMs, license variants, signatures |
| `plantuml-{windows,linux}-{x64,arm64}`, `plantuml-macos-arm64` | C executables (master only, 30 days) |
| `windows-amd64`, `linux-amd64`, `linux-arm64`, `macos-arm64` | GraalVM native images (release only) |

---

## Release Process

### Version Numbering

```
Release version:     v1.2024.8      (from git tag)
                      ↓
POM version:         1.2024.8       (tag without 'v' prefix)


Snapshot version:    Extracted from src/net/sourceforge/plantuml/version/Version.java
                     Format: X.YYYY.N-SNAPSHOT or X.YYYY.NbetaB-SNAPSHOT
```

### Release Flow

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                            Release Workflow                                     │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│   1. Create tag: git tag v1.2024.8 && git push --tags                           │
│                                                                                 │
│   2. CI detects tag creation by authorized user                                 │
│                                                                                 │
│   3. workflow_config sets:                                                      │
│      • do_release = true                                                        │
│      • do_javadoc = true                                                        │
│                                                                                 │
│   4. All jobs run:                                                              │
│      ┌─────────────────────────────────────────────────────────────────────┐    │
│      │  jdk8 ──────────────┐                                               │    │
│      │  test_linux ────────┤                                               │    │
│      │  build_artifacts ───┼──► upload ──┬──► docker_build ─► docker_merge │    │
│      │  native images ─────┘             │                                 │    │
│      │  deploy_site_to_gh_page           └──► trigger_plantuml_eclipse     │    │
│      │  build_for_sonar, vega_engines                                      │    │
│      └─────────────────────────────────────────────────────────────────────┘    │
│                                                                                 │
│   5. Artifacts published to:                                                    │
│      • GitHub Releases                                                          │
│      • Maven Central (OSSRH)                                                    │
│      • Docker Hub & GitHub Container Registry                                   │
│      • GitHub Pages (documentation)                                             │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

### Snapshot Flow

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           Snapshot Workflow                                     │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│   Trigger: Push to master by 'arnaudroques' or 'The-Lum'                        │
│                                                                                 │
│   workflow_config sets:                                                         │
│      • do_snapshot_release = true                                               │
│      • do_javadoc = true                                                        │
│                                                                                 │
│   Actions:                                                                      │
│      • Run release-snapshot.sh (JARs, plus the C executables that built)        │
│      • Publish to Maven Central Snapshots                                       │
│      • Update GitHub Pages documentation                                        │
│                                                                                 │
│   NOT triggered:                                                                │
│      • Docker push                                                              │
│      • Eclipse plugin trigger                                                   │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## Secrets Required

| Secret Name                      | Used By                    | Purpose                        |
|----------------------------------|----------------------------|--------------------------------|
| `ARTIFACT_SIGNING_KEY`           | build_artifacts, upload    | GPG key for signing artifacts  |
| `ARTIFACT_SIGNING_PASSPHRASE`    | build_artifacts, upload    | GPG key passphrase             |
| `CENTRAL_USERNAME`               | upload                     | Maven Central username         |
| `CENTRAL_PASSWORD`               | upload                     | Maven Central password         |
| `DOCKERHUB_USERNAME`             | docker_build, docker_merge | Docker Hub login               |
| `DOCKERHUB_TOKEN`                | docker_build, docker_merge | Docker Hub access token        |
| `GITHUB_TOKEN`                   | (automatic)                | GitHub API access              |
| `SONAR_TOKEN`                    | build_for_sonar            | SonarQube analysis             |
| `PLANTUML_ECLIPSE_DISPATCH_TOKEN`| trigger_eclipse_release    | Cross-repo workflow dispatch   |

---

## Quick Reference

### Common Operations

```bash
# Trigger a release (authorized users only)
git tag v1.2024.8
git push origin v1.2024.8

# Manually trigger workflow
# Go to Actions → CI → Run workflow

# Download artifacts from any build
# Go to Actions → Select run → Artifacts section
```

### Local Development

```bash
# Build main JAR (mirrors CI)
gradle clean build -x test

# Build JavaScript version
gradle :plantuml-js:jsZip

# Run tests
gradle test

# Generate full site
gradle siteAssemble

# Build all license variants (asl, bsd, epl, lgpl, mit, gplv2, mit-light)
# By default, these are only built in CI environments
gradle clean build -x test -Pci
```

---

*Documentation generated for PlantUML CI/CD pipeline - ci.yml*
