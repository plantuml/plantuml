#!/usr/bin/env python3
"""Puts the ELK jars and what they need at run time into .clide/, for clide.

Usage:
    python3 tools/clide_elk/fetch_elk_jars.py

Gradle gets ELK from Maven Central, but clide only knows the jars of .clide/.
Without these ones it reports false errors in net.sourceforge.plantuml.elk, and
ElkPortTest cannot check anything.

The jars (about 9 MB) are ignored by git. Run this before start_clide.py: clide
reads .clide/ only when its daemon starts. Running it again is harmless: a jar
already there with the right checksum is kept. A jar found in the local Gradle
cache is copied from it, the others are downloaded.

When the version of ELK or Xtext changes in gradle/libs.versions.toml, JARS below
must follow; this script refuses to run until it does.
"""
import hashlib
import os
import re
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
TARGET = ROOT / ".clide"
VERSIONS = ROOT / "gradle" / "libs.versions.toml"

# Maven Central, then its mirror hosted by Google: Maven Central answers
# "429 Too Many Requests" to busy addresses, such as those of cloud sandboxes
REPOSITORIES = [
    "https://repo1.maven.org/maven2",
    "https://maven-central.storage-download.googleapis.com/maven2",
]

GRADLE_CACHE = Path(os.environ.get("GRADLE_USER_HOME") or Path.home() / ".gradle") / "caches/modules-2/files-2.1"

ELK = "0.12.2"
XTEXT = "2.45.0"

# group, artifact, version, sha256: the Gradle runtime classpath of the four
# ELK/Xtext dependencies of build.gradle.kts
JARS = [
    ("com.google.errorprone", "error_prone_annotations", "2.52.0",
     "24822b246a2da324006fc5a1c940b1d2cf9cd716e530155c39fea695d5ab01c4"),
    ("com.google.guava", "failureaccess", "1.0.3",
     "cbfc3906b19b8f55dd7cfd6dfe0aa4532e834250d7f080bd8d211a3e246b59cb"),
    ("com.google.guava", "guava", "33.8.0-jre",
     "97b79ec3f2c0a6313a0c2df51ce1abdf8907e6531803467b81efcaaf99b35161"),
    ("com.google.guava", "listenablefuture", "9999.0-empty-to-avoid-conflict-with-guava",
     "b372a037d4230aa57fbeffdef30fd6123f9c0c2db85d0aced00c91b974f33f99"),
    ("com.google.j2objc", "j2objc-annotations", "3.1",
     "84d3a150518485f8140ea99b8a985656749629f6433c92b80c75b36aba3b099b"),
    ("org.eclipse.elk", "org.eclipse.elk.alg.common", ELK,
     "0a8066c6e0e4befa6e79b1a80f93d9f43a6eb33df642a8afa59997044769150c"),
    ("org.eclipse.elk", "org.eclipse.elk.alg.layered", ELK,
     "d6a0b1420a9af9fe332c56af4eb4a58adcd99b0abea0c67cc7147e98ead3e408"),
    ("org.eclipse.elk", "org.eclipse.elk.alg.mrtree", ELK,
     "cc552c907db00306cfe09dc25797b63f3865cf872e61c5f2a5900f38c0b91ea9"),
    ("org.eclipse.elk", "org.eclipse.elk.core", ELK,
     "c144176a4e1baef3197f528e34c60db3954960709465ec034a5fe5c35e72d38b"),
    ("org.eclipse.elk", "org.eclipse.elk.graph", ELK,
     "b9987a91f73d162228f233a587fbc3febb2f4b48f11b22e7de6fa6c673f6af49"),
    ("org.eclipse.emf", "org.eclipse.emf.common", "2.12.0",
     "80b9ddd0174bbc5623767ed9f4c96b17ae98ffaefb8edbcc780d59b0d7efef83"),
    ("org.eclipse.emf", "org.eclipse.emf.ecore", "2.12.0",
     "2ac691cc4fa09fdf18beef6bdd457b7bdfe4d301f9707a8c89c6cb209139f4f9"),
    ("org.eclipse.emf", "org.eclipse.emf.ecore.xmi", "2.12.0",
     "b8c305ee775d885a089256c5b681f64dce78fc821d2714a2194c894048c03e11"),
    ("org.eclipse.xtext", "org.eclipse.xtext.xbase.lib", XTEXT,
     "d2a891be5f9fb97f3b6d6fd2c87319553e385c707f3ff42d920e92463fd96676"),
    ("org.jspecify", "jspecify", "1.0.1",
     "070d75f261fe4c5b8202508366715f7f2d4660f88c8ef7e6d3575e48c9683b66"),
]


def check_versions():
    text = VERSIONS.read_text(encoding="utf-8")
    for key, expected in (("elk", ELK), ("xtext-xbase", XTEXT)):
        found = re.search(r'^%s\s*=\s*"([^"]+)"' % re.escape(key), text, re.MULTILINE)
        if found is None:
            sys.exit("%s: no version for '%s'" % (VERSIONS, key))
        if found.group(1) != expected:
            sys.exit("%s is %s in %s but %s in this script: update JARS (versions and sha256)"
                     % (key, found.group(1), VERSIONS.name, expected))


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def from_gradle_cache(group, artifact, version, name, expected):
    for jar in (GRADLE_CACHE / group / artifact / version).glob("*/" + name):
        data = jar.read_bytes()
        if sha256(data) == expected:
            return data
    return None


def download(path, expected):
    errors = []
    for repository in list(REPOSITORIES):
        url = repository + "/" + path
        try:
            with urllib.request.urlopen(url, timeout=60) as response:
                data = response.read()
        except OSError as e:
            errors.append("%s: %s" % (url, e))
            # Not asked again for the next jars, unless it is the last one
            if len(REPOSITORIES) > 1:
                REPOSITORIES.remove(repository)
            continue
        if sha256(data) != expected:
            sys.exit("Wrong sha256 for %s: expected %s, got %s" % (url, expected, sha256(data)))
        return data
    sys.exit("Cannot download " + "\n".join(errors))


def remove_other_versions(artifact, name):
    for old in TARGET.glob(artifact + "-[0-9]*.jar"):
        if old.name != name:
            old.unlink()
            print("removed     " + old.name)


def main():
    check_versions()
    for group, artifact, version, expected in JARS:
        name = "%s-%s.jar" % (artifact, version)
        target = TARGET / name
        if target.is_file() and sha256(target.read_bytes()) == expected:
            print("up to date  " + name)
        else:
            data = from_gradle_cache(group, artifact, version, name, expected)
            origin = "from Gradle "
            if data is None:
                data = download("/".join([group.replace(".", "/"), artifact, version, name]), expected)
                origin = "downloaded  "
            partial = target.with_name(name + ".part")
            partial.write_bytes(data)
            partial.replace(target)
            print(origin + name)
        remove_other_versions(artifact, name)
    print("%d jars in %s. Restart the clide daemon if it is already running." % (len(JARS), TARGET))


if __name__ == "__main__":
    main()
