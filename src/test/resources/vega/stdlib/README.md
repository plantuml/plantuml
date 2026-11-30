# Standard library examples — Vega test plan

## Objective

Provide requirement-based non-regression tests for the examples organized by built-in library or sprite collection.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

| Group | Topic | Tests |
|-------|-------|------:|
| T01 | Adaml | 1 |
| T02 | Archimate | 4 |
| T03 | AWS | 1 |
| T04 | Awslib | 1 |
| T05 | Awslib14 | 1 |
| T06 | Azure | 3 |
| T07 | Bootstrap | 1 |
| T08 | C4 | 6 |
| T09 | Cloudinsight | 1 |
| T10 | Cloudogu | 1 |
| T11 | Domainstory | 1 |
| T12 | Edgy | 5 |
| T13 | Eip | 3 |
| T14 | Elastic | 1 |
| T15 | GCP | 1 |
| T16 | K8S | 1 |
| T17 | Kubernetes | 1 |
| T18 | Logos | 1 |
| T19 | Material2 | 1 |
| T20 | Material7 | 5 |
| T21 | Office | 9 |
| T22 | Osa | 1 |
| T23 | Osa2 | 2 |
| T24 | Preproc | 9 |
| T25 | Tupadr3 | 1 |
| T26 | Unknown Sprite | 1 |

## Test matrix

| Requirement | Test ID | File | Coverage | Expected outputs | Support files |
|-------------|---------|------|----------|------------------|---------------|
| T01 — Adaml | `adaml/example` | `adaml/example.puml` | Regression case for Example. | SVG | — |
| T02 — Archimate | `archimate/Archimate-Elements` | `archimate/Archimate-Elements.puml` | Regression case for Archimate Elements. | SVG | — |
| T02 — Archimate | `archimate/archimate_deployment` | `archimate/archimate_deployment.puml` | Regression case for Archimate Deployment. | SVG | — |
| T02 — Archimate | `archimate/example` | `archimate/example.puml` | Regression case for Example. | SVG | — |
| T02 — Archimate | `archimate/theme` | `archimate/theme.puml` | Regression case for Theme. | SVG | — |
| T03 — AWS | `aws/s3` | `aws/s3.puml` | Regression case for S3. | SVG | — |
| T04 — Awslib | `awslib/iot` | `awslib/iot.puml` | Regression case for Iot. | SVG | — |
| T05 — Awslib14 | `awslib14/raster` | `awslib14/raster.puml` | Regression case for Raster. | SVG | — |
| T06 — Azure | `azure/azure_iot` | `azure/azure_iot.puml` | Regression case for Azure Iot. | SVG | — |
| T06 — Azure | `azure/azure_simple` | `azure/azure_simple.puml` | Regression case for Azure Simple. | SVG | — |
| T06 — Azure | `azure/example` | `azure/example.puml` | Regression case for Example. | SVG | — |
| T07 — Bootstrap | `bootstrap/example` | `bootstrap/example.puml` | Regression case for Example. | SVG | — |
| T08 — C4 | `c4/c4m_code` | `c4/c4m_code.puml` | Regression case for C4m Code. | SVG | — |
| T08 — C4 | `c4/c4m_component` | `c4/c4m_component.puml` | Regression case for C4m Component. | SVG | — |
| T08 — C4 | `c4/c4m_container` | `c4/c4m_container.puml` | Regression case for C4m Container. | SVG | — |
| T08 — C4 | `c4/c4m_context` | `c4/c4m_context.puml` | Regression case for C4m Context. | SVG | — |
| T08 — C4 | `c4/c4m_deployment` | `c4/c4m_deployment.puml` | Regression case for C4m Deployment. | SVG | — |
| T08 — C4 | `c4/example` | `c4/example.puml` | Regression case for Example. | SVG | — |
| T09 — Cloudinsight | `cloudinsight/example` | `cloudinsight/example.puml` | Regression case for Example. | SVG | — |
| T10 — Cloudogu | `cloudogu/example` | `cloudogu/example.puml` | Regression case for Example. | SVG | — |
| T11 — Domainstory | `domainstory/example` | `domainstory/example.puml` | Regression case for Example. | SVG | — |
| T12 — Edgy | `edgy/example` | `edgy/example.puml` | Regression case for Example. | SVG | — |
| T12 — Edgy | `edgy/example2` | `edgy/example2.puml` | Regression case for Example2. | SVG | — |
| T12 — Edgy | `edgy/listsprite` | `edgy/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T12 — Edgy | `edgy/listsprite2` | `edgy/listsprite2.puml` | Regression case for Listsprite2. | SVG | — |
| T12 — Edgy | `edgy/sprite_from_procedure` | `edgy/sprite_from_procedure.puml` | Regression case for Sprite From Procedure. | SVG | — |
| T13 — Eip | `eip/eip_rabbitmq` | `eip/eip_rabbitmq.puml` | Regression case for Eip Rabbitmq. | SVG | — |
| T13 — Eip | `eip/example` | `eip/example.puml` | Regression case for Example. | SVG | — |
| T13 — Eip | `eip/listsprite` | `eip/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T14 — Elastic | `elastic/example` | `elastic/example.puml` | Regression case for Example. | SVG | — |
| T15 — GCP | `gcp/example` | `gcp/example.puml` | Regression case for Example. | SVG | — |
| T16 — K8S | `k8s/example` | `k8s/example.puml` | Regression case for Example. | SVG | — |
| T17 — Kubernetes | `kubernetes/sprites` | `kubernetes/sprites.puml` | Regression case for Sprites. | SVG | — |
| T18 — Logos | `logos/logos` | `logos/logos.puml` | Regression case for Logos. | SVG | — |
| T19 — Material2 | `material2/example` | `material2/example.puml` | Regression case for Example. | SVG | — |
| T20 — Material7 | `material7/C4NewStyleSample` | `material7/C4NewStyleSample.puml` | Regression case for C4newstylesample. | SVG | — |
| T20 — Material7 | `material7/C4Sample` | `material7/C4Sample.puml` | Regression case for C4sample. | SVG | — |
| T20 — Material7 | `material7/CommonChangedDefaultSample` | `material7/CommonChangedDefaultSample.puml` | Regression case for Commonchangeddefaultsample. | SVG | — |
| T20 — Material7 | `material7/CommonDefaultSample` | `material7/CommonDefaultSample.puml` | Regression case for Commondefaultsample. | SVG | — |
| T20 — Material7 | `material7/OnlySpriteSample` | `material7/OnlySpriteSample.puml` | Regression case for Onlyspritesample. | SVG | — |
| T21 — Office | `office/example` | `office/example.puml` | Regression case for Example. | SVG | — |
| T21 — Office | `office/office_features_mm` | `office/office_features_mm.puml` | Regression case for Office Features Mm. | SVG | — |
| T21 — Office | `office/office_features_wbs` | `office/office_features_wbs.puml` | Regression case for Office Features WBS. | SVG | — |
| T21 — Office | `office/office_network_L3` | `office/office_network_L3.puml` | Regression case for Office Network L3. | SVG | — |
| T21 — Office | `office/office_onboarding_00` | `office/office_onboarding_00.puml` | Regression case for Office Onboarding 00. | SVG | — |
| T21 — Office | `office/office_onboarding_01` | `office/office_onboarding_01.puml` | Regression case for Office Onboarding 01. | SVG | — |
| T21 — Office | `office/office_onboarding_02` | `office/office_onboarding_02.puml` | Regression case for Office Onboarding 02. | SVG | — |
| T21 — Office | `office/office_onboarding_03` | `office/office_onboarding_03.puml` | Regression case for Office Onboarding 03. | SVG | — |
| T21 — Office | `office/office_onboarding_04` | `office/office_onboarding_04.puml` | Regression case for Office Onboarding 04. | SVG | — |
| T22 — Osa | `osa/sprites` | `osa/sprites.puml` | Regression case for Sprites. | SVG | — |
| T23 — Osa2 | `osa2/example` | `osa2/example.puml` | Regression case for Example. | SVG | — |
| T23 — Osa2 | `osa2/listsprite` | `osa2/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T24 — Preproc | `preproc/include_archimate` | `preproc/include_archimate.puml` | Regression case for Include Archimate. | preprocessor output | — |
| T24 — Preproc | `preproc/include_awslib_common` | `preproc/include_awslib_common.puml` | Regression case for Include Awslib Common. | preprocessor output | — |
| T24 — Preproc | `preproc/include_c4_context` | `preproc/include_c4_context.puml` | Regression case for Include C4 Context. | preprocessor output | — |
| T24 — Preproc | `preproc/include_classy_core` | `preproc/include_classy_core.puml` | Regression case for Include Classy Core. | preprocessor output | — |
| T24 — Preproc | `preproc/include_cloudogu_common` | `preproc/include_cloudogu_common.puml` | Regression case for Include Cloudogu Common. | preprocessor output | — |
| T24 — Preproc | `preproc/include_elastic_common` | `preproc/include_elastic_common.puml` | Regression case for Include Elastic Common. | preprocessor output | — |
| T24 — Preproc | `preproc/include_osa2_common` | `preproc/include_osa2_common.puml` | Regression case for Include Osa2 Common. | preprocessor output | — |
| T24 — Preproc | `preproc/include_tupadr3_common` | `preproc/include_tupadr3_common.puml` | Regression case for Include Tupadr3 Common. | preprocessor output | — |
| T24 — Preproc | `preproc/theme_from_library` | `preproc/theme_from_library.puml` | Regression case for Theme From Library. | preprocessor output | — |
| T25 — Tupadr3 | `tupadr3/font_awesome_devicons` | `tupadr3/font_awesome_devicons.puml` | Regression case for Font Awesome Devicons. | SVG | — |
| T26 — Unknown Sprite | `unknown-sprite/unknown_sprite` | `unknown-sprite/unknown_sprite.puml` | Regression case for Unknown Sprite. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
