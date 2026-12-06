# Standard library examples — second collection — Vega test plan

## Objective

Provide requirement-based non-regression tests for the the second collection of standard-library examples, organized by library and version.

See the [Vega README](../README.md) for the test harness and execution notes.

## Test requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Adaml | 1 |
| T02 | Archimate | 3 |
| T03 | Awslib | 1 |
| T04 | Azure | 3 |
| T05 | Bootstrap1 12 1 | 2 |
| T06 | Bootstrap1 13 1 | 2 |
| T07 | C4 | 6 |
| T08 | Cloudinsight | 2 |
| T09 | Cloudogu | 1 |
| T10 | Domainstory | 1 |
| T11 | Edgy | 5 |
| T12 | Eip | 3 |
| T13 | Elastic | 2 |
| T14 | GCP | 1 |
| T15 | Ibm | 1 |
| T16 | K8S | 1 |
| T17 | Material2 1 19 | 1 |
| T18 | Material7 4 47 | 8 |
| T19 | Office | 9 |
| T20 | Osa2 | 3 |
| T21 | Traps | 13 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Adaml | `T01.01` | `adaml/T01.01-example.puml` | Regression case for Example. | SVG | — |
| T02 — Archimate | `T02.01` | `archimate/T02.01-archimate-elements.puml` | Regression case for Archimate Elements. | SVG | — |
|  | `T02.02` | `archimate/T02.02-archimate-deployment.puml` | Regression case for Archimate Deployment. | SVG | — |
|  | `T02.03` | `archimate/T02.03-example.puml` | Regression case for Example. | SVG | — |
| T03 — Awslib | `T03.01` | `awslib/T03.01-example.puml` | Regression case for Example. | SVG | — |
| T04 — Azure | `T04.01` | `azure/T04.01-azure-iot.puml` | Regression case for Azure Iot. | SVG | — |
|  | `T04.02` | `azure/T04.02-azure-simple.puml` | Regression case for Azure Simple. | SVG | — |
|  | `T04.03` | `azure/T04.03-example.puml` | Regression case for Example. | SVG | — |
| T05 — Bootstrap1 12 1 | `T05.01` | `bootstrap1.12.1/T05.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T05.02` | `bootstrap1.12.1/T05.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T06 — Bootstrap1 13 1 | `T06.01` | `bootstrap1.13.1/T06.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T06.02` | `bootstrap1.13.1/T06.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T07 — C4 | `T07.01` | `C4/T07.01-c4m-code.puml` | Regression case for C4m Code. | SVG | — |
|  | `T07.02` | `C4/T07.02-c4m-component.puml` | Regression case for C4m Component. | SVG | — |
|  | `T07.03` | `C4/T07.03-c4m-container.puml` | Regression case for C4m Container. | SVG | — |
|  | `T07.04` | `C4/T07.04-c4m-context.puml` | Regression case for C4m Context. | SVG | — |
|  | `T07.05` | `C4/T07.05-c4m-deployment.puml` | Regression case for C4m Deployment. | SVG | — |
|  | `T07.06` | `C4/T07.06-example.puml` | Regression case for Example. | SVG | — |
| T08 — Cloudinsight | `T08.01` | `cloudinsight/T08.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T08.02` | `cloudinsight/T08.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T09 — Cloudogu | `T09.01` | `cloudogu/T09.01-example.puml` | Regression case for Example. | SVG | — |
| T10 — Domainstory | `T10.01` | `DomainStory/T10.01-example.puml` | Regression case for Example. | SVG | — |
| T11 — Edgy | `T11.01` | `edgy/T11.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T11.02` | `edgy/T11.02-example2.puml` | Regression case for Example2. | SVG | — |
|  | `T11.03` | `edgy/T11.03-example-code.puml` | (Error) (expected status 400) | — | — |
|  | `T11.04` | `edgy/T11.04-listsprite.puml` | Regression case for Listsprite. | SVG | — |
|  | `T11.05` | `edgy/T11.05-listsprite2.puml` | Regression case for Listsprite2. | SVG | — |
| T12 — Eip | `T12.01` | `eip/T12.01-eip-rabbitmq.puml` | Regression case for Eip Rabbitmq. | SVG | — |
|  | `T12.02` | `eip/T12.02-example.puml` | Regression case for Example. | SVG | — |
|  | `T12.03` | `eip/T12.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T13 — Elastic | `T13.01` | `elastic/T13.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T13.02` | `elastic/T13.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T14 — GCP | `T14.01` | `gcp/T14.01-example.puml` | Regression case for Example. | SVG | — |
| T15 — Ibm | `T15.01` | `ibm/T15.01-listsprite.puml` | (Error) (expected status 400) | — | — |
| T16 — K8S | `T16.01` | `k8s/T16.01-example.puml` | Regression case for Example. | SVG | — |
| T17 — Material2 1 19 | `T17.01` | `material2.1.19/T17.01-example.puml` | Regression case for Example. | SVG | — |
| T18 — Material7 4 47 | `T18.01` | `material7.4.47/T18.01-c4newstylesample.puml` | Regression case for C4newstylesample. | SVG | — |
|  | `T18.02` | `material7.4.47/T18.02-c4sample.puml` | Regression case for C4sample. | SVG | — |
|  | `T18.03` | `material7.4.47/T18.03-commonchangeddefaultsample.puml` | Regression case for Commonchangeddefaultsample. | SVG | — |
|  | `T18.04` | `material7.4.47/T18.04-commondefaultsample.puml` | Regression case for Commondefaultsample. | SVG | — |
|  | `T18.05` | `material7.4.47/T18.05-listspritesallsample.puml` | Regression case for Listspritesallsample. | SVG | — |
|  | `T18.06` | `material7.4.47/T18.06-listspritesselectionsample.puml` | Regression case for Listspritesselectionsample. | SVG | — |
|  | `T18.07` | `material7.4.47/T18.07-onlyspritesample.puml` | Regression case for Onlyspritesample. | SVG | — |
|  | `T18.08` | `material7.4.47/T18.08-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T19 — Office | `T19.01` | `office/T19.01-example.puml` | Regression case for Example. | SVG | — |
|  | `T19.02` | `office/T19.02-office-features-mm.puml` | Regression case for Office Features Mm. | SVG | — |
|  | `T19.03` | `office/T19.03-office-features-wbs.puml` | Regression case for Office Features WBS. | SVG | — |
|  | `T19.04` | `office/T19.04-office-network-l3.puml` | Regression case for Office Network L3. | SVG | — |
|  | `T19.05` | `office/T19.05-office-onboarding-00.puml` | Regression case for Office Onboarding 00. | SVG | — |
|  | `T19.06` | `office/T19.06-office-onboarding-01.puml` | Regression case for Office Onboarding 01. | SVG | — |
|  | `T19.07` | `office/T19.07-office-onboarding-02.puml` | Regression case for Office Onboarding 02. | SVG | — |
|  | `T19.08` | `office/T19.08-office-onboarding-03.puml` | Regression case for Office Onboarding 03. | SVG | — |
|  | `T19.09` | `office/T19.09-office-onboarding-04.puml` | Regression case for Office Onboarding 04. | SVG | — |
| T20 — Osa2 | `T20.01` | `osa2/T20.01-examplehardware.puml` | (Error) (expected status 400) | — | — |
|  | `T20.02` | `osa2/T20.02-example.puml` | Regression case for Example. | SVG | — |
|  | `T20.03` | `osa2/T20.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T21 — Traps | `T21.01` | `traps/T21.01-bang-inside-lines.puml` | Regression case for Bang Inside Lines. | SVG | — |
|  | `T21.02` | `traps/T21.02-braces-and-dollars-in-notes.puml` | Regression case for Braces And Dollars In Notes. | SVG | — |
|  | `T21.03` | `traps/T21.03-comments-with-python-words.puml` | Regression case for Comments With Python Words. | SVG | — |
|  | `T21.04` | `traps/T21.04-include-and-subparts.puml` | Regression case for Include And Subparts. | SVG | include file |
|  | `T21.05` | `traps/T21.05-indented-legacy-directives.puml` | Regression case for Indented Legacy Directives. | SVG | — |
|  | `T21.06` | `traps/T21.06-json-with-braces.puml` | Regression case for JSON With Braces. | SVG | — |
|  | `T21.07` | `traps/T21.07-legacy-conditions-with-bang.puml` | Regression case for Legacy Conditions With Bang. | SVG | — |
|  | `T21.08` | `traps/T21.08-legacy-functions-in-text.puml` | Regression case for Legacy Functions In Text. | SVG | — |
|  | `T21.09` | `traps/T21.09-legacy-procedure-called-with-bang.puml` | Regression case for Legacy Procedure Called With Bang. | SVG | — |
|  | `T21.10` | `traps/T21.10-pragma-and-teoz.puml` | Regression case for Pragma And Teoz. | SVG | — |
|  | `T21.11` | `traps/T21.11-python-keywords-as-legacy-names.puml` | Regression case for Python Keywords As Legacy Names. | SVG | — |
|  | `T21.12` | `traps/T21.12-unquoted-final-local-global.puml` | Regression case for Unquoted Final Local Global. | SVG | — |
|  | `T21.13` | `traps/T21.13-yaml-with-braces.puml` | Regression case for YAML With Braces. | SVG | — |
