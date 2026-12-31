# `.clide`

## 📋 Overview

The `.clide` directory contains the resources for the [Command Line IDE (`CLIDE`)](https://github.com/plantuml/clide), and particularly when used with AI agents.

## 📦️ Sources of those stubs

See sources of those stubs, here:
- [`tools/clide_stubs`](/tools/clide_stubs)

## 📐 ELK jars

The ELK jars are not committed. This command puts them here, where git ignores them:

```bash
python3 tools/clide_elk/fetch_elk_jars.py
```

Run it before starting the `CLIDE` daemon, which reads this directory only when it starts.
See [`tools/clide_elk`](/tools/clide_elk).

Git ignores every jar of this directory, except `*-stub.jar` and `opentest4j-*.jar`:
name a new stub `<something>-stub.jar`, or add an exception to [`.gitignore`](/.gitignore).

## 🔖 Reference

- [Command Line IDE (`CLIDE`)](https://github.com/plantuml/clide)
- [What clide is for?](/CLAUDE-FIXING-ISSUES.md#13-clide)