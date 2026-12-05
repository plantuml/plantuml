# Standard library examples — second collection — Vega test plan

## Objective

Provide requirement-based non-regression tests for the the second collection of standard-library examples, organized by library and version.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Adaml | 1 |
| R02 | Archimate | 3 |
| R03 | Awslib | 1 |
| R04 | Azure | 3 |
| R05 | Bootstrap1 12 1 | 2 |
| R06 | Bootstrap1 13 1 | 2 |
| R07 | C4 | 6 |
| R08 | Cloudinsight | 2 |
| R09 | Cloudogu | 1 |
| R10 | Domainstory | 1 |
| R11 | Edgy | 5 |
| R12 | Eip | 3 |
| R13 | Elastic | 2 |
| R14 | GCP | 1 |
| R15 | Ibm | 1 |
| R16 | K8S | 1 |
| R17 | Material2 1 19 | 1 |
| R18 | Material7 4 47 | 8 |
| R19 | Office | 9 |
| R20 | Osa2 | 3 |
| R21 | Traps | 13 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Adaml | `R01.01` | `adaml/R01.01-example.puml` | Regression case for Example. | SVG | — |
| R02 — Archimate | `R02.01` | `archimate/R02.01-archimate-elements.puml` | Regression case for Archimate Elements. | SVG | — |
|  | `R02.02` | `archimate/R02.02-archimate-deployment.puml` | Regression case for Archimate Deployment. | SVG | — |
|  | `R02.03` | `archimate/R02.03-example.puml` | Regression case for Example. | SVG | — |
| R03 — Awslib | `R03.01` | `awslib/R03.01-example.puml` | Regression case for Example. | SVG | — |
| R04 — Azure | `R04.01` | `azure/R04.01-azure-iot.puml` | Regression case for Azure Iot. | SVG | — |
|  | `R04.02` | `azure/R04.02-azure-simple.puml` | Regression case for Azure Simple. | SVG | — |
|  | `R04.03` | `azure/R04.03-example.puml` | Regression case for Example. | SVG | — |
| R05 — Bootstrap1 12 1 | `R05.01` | `bootstrap1.12.1/R05.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R05.02` | `bootstrap1.12.1/R05.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R06 — Bootstrap1 13 1 | `R06.01` | `bootstrap1.13.1/R06.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R06.02` | `bootstrap1.13.1/R06.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R07 — C4 | `R07.01` | `C4/R07.01-c4m-code.puml` | Regression case for C4m Code. | SVG | — |
|  | `R07.02` | `C4/R07.02-c4m-component.puml` | Regression case for C4m Component. | SVG | — |
|  | `R07.03` | `C4/R07.03-c4m-container.puml` | Regression case for C4m Container. | SVG | — |
|  | `R07.04` | `C4/R07.04-c4m-context.puml` | Regression case for C4m Context. | SVG | — |
|  | `R07.05` | `C4/R07.05-c4m-deployment.puml` | Regression case for C4m Deployment. | SVG | — |
|  | `R07.06` | `C4/R07.06-example.puml` | Regression case for Example. | SVG | — |
| R08 — Cloudinsight | `R08.01` | `cloudinsight/R08.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R08.02` | `cloudinsight/R08.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R09 — Cloudogu | `R09.01` | `cloudogu/R09.01-example.puml` | Regression case for Example. | SVG | — |
| R10 — Domainstory | `R10.01` | `DomainStory/R10.01-example.puml` | Regression case for Example. | SVG | — |
| R11 — Edgy | `R11.01` | `edgy/R11.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R11.02` | `edgy/R11.02-example2.puml` | Regression case for Example2. | SVG | — |
|  | `R11.03` | `edgy/R11.03-example-code.puml` | (Error) (expected status 400) | — | — |
|  | `R11.04` | `edgy/R11.04-listsprite.puml` | Regression case for Listsprite. | SVG | — |
|  | `R11.05` | `edgy/R11.05-listsprite2.puml` | Regression case for Listsprite2. | SVG | — |
| R12 — Eip | `R12.01` | `eip/R12.01-eip-rabbitmq.puml` | Regression case for Eip Rabbitmq. | SVG | — |
|  | `R12.02` | `eip/R12.02-example.puml` | Regression case for Example. | SVG | — |
|  | `R12.03` | `eip/R12.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R13 — Elastic | `R13.01` | `elastic/R13.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R13.02` | `elastic/R13.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R14 — GCP | `R14.01` | `gcp/R14.01-example.puml` | Regression case for Example. | SVG | — |
| R15 — Ibm | `R15.01` | `ibm/R15.01-listsprite.puml` | (Error) (expected status 400) | — | — |
| R16 — K8S | `R16.01` | `k8s/R16.01-example.puml` | Regression case for Example. | SVG | — |
| R17 — Material2 1 19 | `R17.01` | `material2.1.19/R17.01-example.puml` | Regression case for Example. | SVG | — |
| R18 — Material7 4 47 | `R18.01` | `material7.4.47/R18.01-c4newstylesample.puml` | Regression case for C4newstylesample. | SVG | — |
|  | `R18.02` | `material7.4.47/R18.02-c4sample.puml` | Regression case for C4sample. | SVG | — |
|  | `R18.03` | `material7.4.47/R18.03-commonchangeddefaultsample.puml` | Regression case for Commonchangeddefaultsample. | SVG | — |
|  | `R18.04` | `material7.4.47/R18.04-commondefaultsample.puml` | Regression case for Commondefaultsample. | SVG | — |
|  | `R18.05` | `material7.4.47/R18.05-listspritesallsample.puml` | Regression case for Listspritesallsample. | SVG | — |
|  | `R18.06` | `material7.4.47/R18.06-listspritesselectionsample.puml` | Regression case for Listspritesselectionsample. | SVG | — |
|  | `R18.07` | `material7.4.47/R18.07-onlyspritesample.puml` | Regression case for Onlyspritesample. | SVG | — |
|  | `R18.08` | `material7.4.47/R18.08-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R19 — Office | `R19.01` | `office/R19.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R19.02` | `office/R19.02-office-features-mm.puml` | Regression case for Office Features Mm. | SVG | — |
|  | `R19.03` | `office/R19.03-office-features-wbs.puml` | Regression case for Office Features WBS. | SVG | — |
|  | `R19.04` | `office/R19.04-office-network-l3.puml` | Regression case for Office Network L3. | SVG | — |
|  | `R19.05` | `office/R19.05-office-onboarding-00.puml` | Regression case for Office Onboarding 00. | SVG | — |
|  | `R19.06` | `office/R19.06-office-onboarding-01.puml` | Regression case for Office Onboarding 01. | SVG | — |
|  | `R19.07` | `office/R19.07-office-onboarding-02.puml` | Regression case for Office Onboarding 02. | SVG | — |
|  | `R19.08` | `office/R19.08-office-onboarding-03.puml` | Regression case for Office Onboarding 03. | SVG | — |
|  | `R19.09` | `office/R19.09-office-onboarding-04.puml` | Regression case for Office Onboarding 04. | SVG | — |
| R20 — Osa2 | `R20.01` | `osa2/R20.01-examplehardware.puml` | (Error) (expected status 400) | — | — |
|  | `R20.02` | `osa2/R20.02-example.puml` | Regression case for Example. | SVG | — |
|  | `R20.03` | `osa2/R20.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R21 — Traps | `R21.01` | `traps/R21.01-bang-inside-lines.puml` | Regression case for Bang Inside Lines. | SVG | — |
|  | `R21.02` | `traps/R21.02-braces-and-dollars-in-notes.puml` | Regression case for Braces And Dollars In Notes. | SVG | — |
|  | `R21.03` | `traps/R21.03-comments-with-python-words.puml` | Regression case for Comments With Python Words. | SVG | — |
|  | `R21.04` | `traps/R21.04-include-and-subparts.puml` | Regression case for Include And Subparts. | SVG | include file |
|  | `R21.05` | `traps/R21.05-indented-legacy-directives.puml` | Regression case for Indented Legacy Directives. | SVG | — |
|  | `R21.06` | `traps/R21.06-json-with-braces.puml` | Regression case for JSON With Braces. | SVG | — |
|  | `R21.07` | `traps/R21.07-legacy-conditions-with-bang.puml` | Regression case for Legacy Conditions With Bang. | SVG | — |
|  | `R21.08` | `traps/R21.08-legacy-functions-in-text.puml` | Regression case for Legacy Functions In Text. | SVG | — |
|  | `R21.09` | `traps/R21.09-legacy-procedure-called-with-bang.puml` | Regression case for Legacy Procedure Called With Bang. | SVG | — |
|  | `R21.10` | `traps/R21.10-pragma-and-teoz.puml` | Regression case for Pragma And Teoz. | SVG | — |
|  | `R21.11` | `traps/R21.11-python-keywords-as-legacy-names.puml` | Regression case for Python Keywords As Legacy Names. | SVG | — |
|  | `R21.12` | `traps/R21.12-unquoted-final-local-global.puml` | Regression case for Unquoted Final Local Global. | SVG | — |
|  | `R21.13` | `traps/R21.13-yaml-with-braces.puml` | Regression case for YAML With Braces. | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
