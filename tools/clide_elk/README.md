# ELK jars for clide

ELK is a dependency of `build.gradle.kts`, but
[clide](https://github.com/plantuml/clide) does not read Gradle files: it only knows
the jars of `.clide/`. Without the ELK jars, it reports false errors in
`net.sourceforge.plantuml.elk` and `ElkPortTest` cannot check anything.

```bash
python3 tools/clide_elk/fetch_elk_jars.py
```

Run it before `start_clide.py`: the daemon reads `.clide/` only when it starts.

## What it does

- It puts 15 jars (about 9 MB) into `.clide/`: ELK, Xtext, EMF, Guava and their own
  dependencies. Git ignores them.
- A jar that is already there with the right sha256 is kept.
- Otherwise the jar is copied from the local Gradle cache, or downloaded from Maven
  Central. When Maven Central refuses (it answers `429 Too Many Requests` to busy
  addresses, such as those of cloud sandboxes), the jar comes from its mirror hosted by
  Google.
- A file with another sha256 is refused, wherever it comes from.
- The other versions of the same jars are removed from `.clide/`.

It needs Python 3 and nothing else.

## When the version of ELK or Xtext changes

The script stops when `elk` or `xtext-xbase` in `gradle/libs.versions.toml` is not the
version it knows. Update `ELK`, `XTEXT` and `JARS` in the script. `JARS` is the part of the
Gradle runtime classpath that comes from ELK and Xtext:

```bash
gradle dependencies --configuration runtimeClasspath   # the versions
sha256sum <jar>                                        # for each jar
```

## Why not a stub, as for TeaVM and Ant

With a [stub](/tools/clide_stubs) the code would compile, but nothing could run: the ELK
tests need the real layout engine.
