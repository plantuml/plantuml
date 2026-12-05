# Standard library examples — Vega test plan

## Objective

Provide requirement-based non-regression tests for the examples organized by built-in library or sprite collection.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| R01 | Adaml | 1 |
| R02 | Archimate | 4 |
| R03 | AWS | 1 |
| R04 | Awslib | 1 |
| R05 | Awslib14 | 1 |
| R06 | Azure | 3 |
| R07 | Bootstrap | 1 |
| R08 | C4 | 6 |
| R09 | Cloudinsight | 1 |
| R10 | Cloudogu | 1 |
| R11 | Domainstory | 1 |
| R12 | Edgy | 5 |
| R13 | Eip | 3 |
| R14 | Elastic | 1 |
| R15 | GCP | 1 |
| R16 | K8S | 1 |
| R17 | Kubernetes | 1 |
| R18 | Logos | 1 |
| R19 | Material2 | 1 |
| R20 | Material7 | 5 |
| R21 | Office | 9 |
| R22 | Osa | 1 |
| R23 | Osa2 | 2 |
| R24 | Preproc | 9 |
| R25 | Tupadr3 | 1 |
| R26 | Unknown Sprite | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| R01 — Adaml | `R01.01` | `adaml/R01.01-example.puml` | Regression case for Example. | SVG | — |
| R02 — Archimate | `R02.01` | `archimate/R02.01-archimate-elements.puml` | Regression case for Archimate Elements. | SVG | — |
|  | `R02.02` | `archimate/R02.02-archimate-deployment.puml` | Regression case for Archimate Deployment. | SVG | — |
|  | `R02.03` | `archimate/R02.03-example.puml` | Regression case for Example. | SVG | — |
|  | `R02.04` | `archimate/R02.04-theme.puml` | Regression case for Theme. | SVG | — |
| R03 — AWS | `R03.01` | `aws/R03.01-s3.puml` | Regression case for S3. | SVG | — |
| R04 — Awslib | `R04.01` | `awslib/R04.01-iot.puml` | Regression case for Iot. | SVG | — |
| R05 — Awslib14 | `R05.01` | `awslib14/R05.01-raster.puml` | Regression case for Raster. | SVG | — |
| R06 — Azure | `R06.01` | `azure/R06.01-azure-iot.puml` | Regression case for Azure Iot. | SVG | — |
|  | `R06.02` | `azure/R06.02-azure-simple.puml` | Regression case for Azure Simple. | SVG | — |
|  | `R06.03` | `azure/R06.03-example.puml` | Regression case for Example. | SVG | — |
| R07 — Bootstrap | `R07.01` | `bootstrap/R07.01-example.puml` | Regression case for Example. | SVG | — |
| R08 — C4 | `R08.01` | `c4/R08.01-c4m-code.puml` | Regression case for C4m Code. | SVG | — |
|  | `R08.02` | `c4/R08.02-c4m-component.puml` | Regression case for C4m Component. | SVG | — |
|  | `R08.03` | `c4/R08.03-c4m-container.puml` | Regression case for C4m Container. | SVG | — |
|  | `R08.04` | `c4/R08.04-c4m-context.puml` | Regression case for C4m Context. | SVG | — |
|  | `R08.05` | `c4/R08.05-c4m-deployment.puml` | Regression case for C4m Deployment. | SVG | — |
|  | `R08.06` | `c4/R08.06-example.puml` | Regression case for Example. | SVG | — |
| R09 — Cloudinsight | `R09.01` | `cloudinsight/R09.01-example.puml` | Regression case for Example. | SVG | — |
| R10 — Cloudogu | `R10.01` | `cloudogu/R10.01-example.puml` | Regression case for Example. | SVG | — |
| R11 — Domainstory | `R11.01` | `domainstory/R11.01-example.puml` | Regression case for Example. | SVG | — |
| R12 — Edgy | `R12.01` | `edgy/R12.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R12.02` | `edgy/R12.02-example2.puml` | Regression case for Example2. | SVG | — |
|  | `R12.03` | `edgy/R12.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
|  | `R12.04` | `edgy/R12.04-listsprite2.puml` | Regression case for Listsprite2. | SVG | — |
|  | `R12.05` | `edgy/R12.05-sprite-from-procedure.puml` | Regression case for Sprite From Procedure. | SVG | — |
| R13 — Eip | `R13.01` | `eip/R13.01-eip-rabbitmq.puml` | Regression case for Eip Rabbitmq. | SVG | — |
|  | `R13.02` | `eip/R13.02-example.puml` | Regression case for Example. | SVG | — |
|  | `R13.03` | `eip/R13.03-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R14 — Elastic | `R14.01` | `elastic/R14.01-example.puml` | Regression case for Example. | SVG | — |
| R15 — GCP | `R15.01` | `gcp/R15.01-example.puml` | Regression case for Example. | SVG | — |
| R16 — K8S | `R16.01` | `k8s/R16.01-example.puml` | Regression case for Example. | SVG | — |
| R17 — Kubernetes | `R17.01` | `kubernetes/R17.01-sprites.puml` | Regression case for Sprites. | SVG | — |
| R18 — Logos | `R18.01` | `logos/R18.01-logos.puml` | Regression case for Logos. | SVG | — |
| R19 — Material2 | `R19.01` | `material2/R19.01-example.puml` | Regression case for Example. | SVG | — |
| R20 — Material7 | `R20.01` | `material7/R20.01-c4newstylesample.puml` | Regression case for C4newstylesample. | SVG | — |
|  | `R20.02` | `material7/R20.02-c4sample.puml` | Regression case for C4sample. | SVG | — |
|  | `R20.03` | `material7/R20.03-commonchangeddefaultsample.puml` | Regression case for Commonchangeddefaultsample. | SVG | — |
|  | `R20.04` | `material7/R20.04-commondefaultsample.puml` | Regression case for Commondefaultsample. | SVG | — |
|  | `R20.05` | `material7/R20.05-onlyspritesample.puml` | Regression case for Onlyspritesample. | SVG | — |
| R21 — Office | `R21.01` | `office/R21.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R21.02` | `office/R21.02-office-features-mm.puml` | Regression case for Office Features Mm. | SVG | — |
|  | `R21.03` | `office/R21.03-office-features-wbs.puml` | Regression case for Office Features WBS. | SVG | — |
|  | `R21.04` | `office/R21.04-office-network-l3.puml` | Regression case for Office Network L3. | SVG | — |
|  | `R21.05` | `office/R21.05-office-onboarding-00.puml` | Regression case for Office Onboarding 00. | SVG | — |
|  | `R21.06` | `office/R21.06-office-onboarding-01.puml` | Regression case for Office Onboarding 01. | SVG | — |
|  | `R21.07` | `office/R21.07-office-onboarding-02.puml` | Regression case for Office Onboarding 02. | SVG | — |
|  | `R21.08` | `office/R21.08-office-onboarding-03.puml` | Regression case for Office Onboarding 03. | SVG | — |
|  | `R21.09` | `office/R21.09-office-onboarding-04.puml` | Regression case for Office Onboarding 04. | SVG | — |
| R22 — Osa | `R22.01` | `osa/R22.01-sprites.puml` | Regression case for Sprites. | SVG | — |
| R23 — Osa2 | `R23.01` | `osa2/R23.01-example.puml` | Regression case for Example. | SVG | — |
|  | `R23.02` | `osa2/R23.02-listsprite.puml` | Regression case for Listsprite. | SVG | — |
| R24 — Preproc | `R24.01` | `preproc/R24.01-include-archimate.puml` | Regression case for Include Archimate. | preprocessor output | — |
|  | `R24.02` | `preproc/R24.02-include-awslib-common.puml` | Regression case for Include Awslib Common. | preprocessor output | — |
|  | `R24.03` | `preproc/R24.03-include-c4-context.puml` | Regression case for Include C4 Context. | preprocessor output | — |
|  | `R24.04` | `preproc/R24.04-include-classy-core.puml` | Regression case for Include Classy Core. | preprocessor output | — |
|  | `R24.05` | `preproc/R24.05-include-cloudogu-common.puml` | Regression case for Include Cloudogu Common. | preprocessor output | — |
|  | `R24.06` | `preproc/R24.06-include-elastic-common.puml` | Regression case for Include Elastic Common. | preprocessor output | — |
|  | `R24.07` | `preproc/R24.07-include-osa2-common.puml` | Regression case for Include Osa2 Common. | preprocessor output | — |
|  | `R24.08` | `preproc/R24.08-include-tupadr3-common.puml` | Regression case for Include Tupadr3 Common. | preprocessor output | — |
|  | `R24.09` | `preproc/R24.09-theme-from-library.puml` | Regression case for Theme From Library. | preprocessor output | — |
| R25 — Tupadr3 | `R25.01` | `tupadr3/R25.01-font-awesome-devicons.puml` | Regression case for Font Awesome Devicons. | SVG | — |
| R26 — Unknown Sprite | `R26.01` | `unknown-sprite/R26.01-unknown-sprite.puml` | Regression case for Unknown Sprite. | SVG | — |
## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
