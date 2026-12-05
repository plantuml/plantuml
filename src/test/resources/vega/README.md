# Vega tests

Vega is PlantUML's fixture-based regression suite. It discovers `.puml` files
recursively under this directory and runs them as JUnit tests. Each fixture
contains PlantUML source and can have a YAML header specifying output formats
and expectations, such as a status or error message. Reference outputs are kept
beside the fixtures. Some tests check expectations without a reference file.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

This description of the matrix applies to the individual test-plan directories.
In their matrices, a dash under “Expected outputs” means the fixture checks
status, exception, or other harness expectations without an adjacent output
file. “Support files” lists companion resources.

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.

For example, on Linux or macOS:

```bash
./gradlew test --tests test.vega.VegaTest --rerun-tasks
VEGA_FORCE_WRITE=true ./gradlew test --tests test.vega.VegaTest --rerun-tasks
# Review the generated files, then compare against them:
./gradlew test --tests test.vega.VegaTest --rerun-tasks
```
