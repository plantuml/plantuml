# Standard library examples — second collection — Vega test plan

## Objective

Provide requirement-based non-regression tests for the the second collection of standard-library examples, organized by library and version.

> [!TIP]
> Each `.puml` input is run by `test.vega.VegaTest` and compared with its committed reference output. The matrix lists every PlantUML input currently in this directory; adjacent files show the expected output format.

> A dash under “Expected outputs” means the fixture checks status, exception, or other harness expectations without an adjacent output file. “Support files” lists companion input resources such as GraphML or XMI.

## Requirement groups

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
| T01 — Adaml | `adaml/example` | `adaml/example.puml` | Regression case for Example. | SVG | — |
| T02 — Archimate | `archimate/Archimate-Elements` | `archimate/Archimate-Elements.puml` | Regression case for Archimate Elements. | SVG | — |
| T02 — Archimate | `archimate/archimate_deployment` | `archimate/archimate_deployment.puml` | Regression case for Archimate Deployment. | SVG | — |
| T02 — Archimate | `archimate/example` | `archimate/example.puml` | Regression case for Example. | SVG | — |
| T03 — Awslib | `awslib/example` | `awslib/example.puml` | Regression case for Example. | SVG | — |
| T04 — Azure | `azure/azure_iot` | `azure/azure_iot.puml` | Regression case for Azure Iot. | SVG | — |
| T04 — Azure | `azure/azure_simple` | `azure/azure_simple.puml` | Regression case for Azure Simple. | SVG | — |
| T04 — Azure | `azure/example` | `azure/example.puml` | Regression case for Example. | SVG | — |
| T05 — Bootstrap1 12 1 | `bootstrap1.12.1/example` | `bootstrap1.12.1/example.puml` | Regression case for Example. | SVG | — |
| T05 — Bootstrap1 12 1 | `bootstrap1.12.1/listsprite` | `bootstrap1.12.1/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T06 — Bootstrap1 13 1 | `bootstrap1.13.1/example` | `bootstrap1.13.1/example.puml` | Regression case for Example. | SVG | — |
| T06 — Bootstrap1 13 1 | `bootstrap1.13.1/listsprite` | `bootstrap1.13.1/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T07 — C4 | `C4/c4m_code` | `C4/c4m_code.puml` | Regression case for C4m Code. | SVG | — |
| T07 — C4 | `C4/c4m_component` | `C4/c4m_component.puml` | Regression case for C4m Component. | SVG | — |
| T07 — C4 | `C4/c4m_container` | `C4/c4m_container.puml` | Regression case for C4m Container. | SVG | — |
| T07 — C4 | `C4/c4m_context` | `C4/c4m_context.puml` | Regression case for C4m Context. | SVG | — |
| T07 — C4 | `C4/c4m_deployment` | `C4/c4m_deployment.puml` | Regression case for C4m Deployment. | SVG | — |
| T07 — C4 | `C4/example` | `C4/example.puml` | Regression case for Example. | SVG | — |
| T08 — Cloudinsight | `cloudinsight/example` | `cloudinsight/example.puml` | Regression case for Example. | SVG | — |
| T08 — Cloudinsight | `cloudinsight/listsprite` | `cloudinsight/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T09 — Cloudogu | `cloudogu/example` | `cloudogu/example.puml` | Regression case for Example. | SVG | — |
| T10 — Domainstory | `DomainStory/example` | `DomainStory/example.puml` | Regression case for Example. | SVG | — |
| T11 — Edgy | `edgy/example` | `edgy/example.puml` | Regression case for Example. | SVG | — |
| T11 — Edgy | `edgy/example2` | `edgy/example2.puml` | Regression case for Example2. | SVG | — |
| T11 — Edgy | `edgy/example_code` | `edgy/example_code.puml` | (Error) (expected status 400) | — | — |
| T11 — Edgy | `edgy/listsprite` | `edgy/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T11 — Edgy | `edgy/listsprite2` | `edgy/listsprite2.puml` | Regression case for Listsprite2. | SVG | — |
| T12 — Eip | `eip/eip_rabbitmq` | `eip/eip_rabbitmq.puml` | Regression case for Eip Rabbitmq. | SVG | — |
| T12 — Eip | `eip/example` | `eip/example.puml` | Regression case for Example. | SVG | — |
| T12 — Eip | `eip/listsprite` | `eip/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T13 — Elastic | `elastic/example` | `elastic/example.puml` | Regression case for Example. | SVG | — |
| T13 — Elastic | `elastic/listsprite` | `elastic/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T14 — GCP | `gcp/example` | `gcp/example.puml` | Regression case for Example. | SVG | — |
| T15 — Ibm | `ibm/listsprite` | `ibm/listsprite.puml` | (Error) (expected status 400) | — | — |
| T16 — K8S | `k8s/example` | `k8s/example.puml` | Regression case for Example. | SVG | — |
| T17 — Material2 1 19 | `material2.1.19/example` | `material2.1.19/example.puml` | Regression case for Example. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/C4NewStyleSample` | `material7.4.47/C4NewStyleSample.puml` | Regression case for C4newstylesample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/C4Sample` | `material7.4.47/C4Sample.puml` | Regression case for C4sample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/CommonChangedDefaultSample` | `material7.4.47/CommonChangedDefaultSample.puml` | Regression case for Commonchangeddefaultsample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/CommonDefaultSample` | `material7.4.47/CommonDefaultSample.puml` | Regression case for Commondefaultsample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/ListSpritesAllSample` | `material7.4.47/ListSpritesAllSample.puml` | Regression case for Listspritesallsample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/ListSpritesSelectionSample` | `material7.4.47/ListSpritesSelectionSample.puml` | Regression case for Listspritesselectionsample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/OnlySpriteSample` | `material7.4.47/OnlySpriteSample.puml` | Regression case for Onlyspritesample. | SVG | — |
| T18 — Material7 4 47 | `material7.4.47/listsprite` | `material7.4.47/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T19 — Office | `office/example` | `office/example.puml` | Regression case for Example. | SVG | — |
| T19 — Office | `office/office_features_mm` | `office/office_features_mm.puml` | Regression case for Office Features Mm. | SVG | — |
| T19 — Office | `office/office_features_wbs` | `office/office_features_wbs.puml` | Regression case for Office Features WBS. | SVG | — |
| T19 — Office | `office/office_network_L3` | `office/office_network_L3.puml` | Regression case for Office Network L3. | SVG | — |
| T19 — Office | `office/office_onboarding_00` | `office/office_onboarding_00.puml` | Regression case for Office Onboarding 00. | SVG | — |
| T19 — Office | `office/office_onboarding_01` | `office/office_onboarding_01.puml` | Regression case for Office Onboarding 01. | SVG | — |
| T19 — Office | `office/office_onboarding_02` | `office/office_onboarding_02.puml` | Regression case for Office Onboarding 02. | SVG | — |
| T19 — Office | `office/office_onboarding_03` | `office/office_onboarding_03.puml` | Regression case for Office Onboarding 03. | SVG | — |
| T19 — Office | `office/office_onboarding_04` | `office/office_onboarding_04.puml` | Regression case for Office Onboarding 04. | SVG | — |
| T20 — Osa2 | `osa2/ExampleHardware` | `osa2/ExampleHardware.puml` | (Error) (expected status 400) | — | — |
| T20 — Osa2 | `osa2/example` | `osa2/example.puml` | Regression case for Example. | SVG | — |
| T20 — Osa2 | `osa2/listsprite` | `osa2/listsprite.puml` | Regression case for Listsprite. | SVG | — |
| T21 — Traps | `traps/bang_inside_lines` | `traps/bang_inside_lines.puml` | Regression case for Bang Inside Lines. | SVG | — |
| T21 — Traps | `traps/braces_and_dollars_in_notes` | `traps/braces_and_dollars_in_notes.puml` | Regression case for Braces And Dollars In Notes. | SVG | — |
| T21 — Traps | `traps/comments_with_python_words` | `traps/comments_with_python_words.puml` | Regression case for Comments With Python Words. | SVG | — |
| T21 — Traps | `traps/include_and_subparts` | `traps/include_and_subparts.puml` | Regression case for Include And Subparts. | SVG | include file |
| T21 — Traps | `traps/indented_legacy_directives` | `traps/indented_legacy_directives.puml` | Regression case for Indented Legacy Directives. | SVG | — |
| T21 — Traps | `traps/json_with_braces` | `traps/json_with_braces.puml` | Regression case for JSON With Braces. | SVG | — |
| T21 — Traps | `traps/legacy_conditions_with_bang` | `traps/legacy_conditions_with_bang.puml` | Regression case for Legacy Conditions With Bang. | SVG | — |
| T21 — Traps | `traps/legacy_functions_in_text` | `traps/legacy_functions_in_text.puml` | Regression case for Legacy Functions In Text. | SVG | — |
| T21 — Traps | `traps/legacy_procedure_called_with_bang` | `traps/legacy_procedure_called_with_bang.puml` | Regression case for Legacy Procedure Called With Bang. | SVG | — |
| T21 — Traps | `traps/pragma_and_teoz` | `traps/pragma_and_teoz.puml` | Regression case for Pragma And Teoz. | SVG | — |
| T21 — Traps | `traps/python_keywords_as_legacy_names` | `traps/python_keywords_as_legacy_names.puml` | Regression case for Python Keywords As Legacy Names. | SVG | — |
| T21 — Traps | `traps/unquoted_final_local_global` | `traps/unquoted_final_local_global.puml` | Regression case for Unquoted Final Local Global. | SVG | — |
| T21 — Traps | `traps/yaml_with_braces` | `traps/yaml_with_braces.puml` | Regression case for YAML With Braces. | SVG | — |

## Execution notes

- Run `test.vega.VegaTest` from the repository root (see `CLAUDE.md`).
- Generate or refresh references with `VEGA_FORCE_WRITE=true`, review the generated files, then re-run without the flag.
- `vega.json`, `vega-summary.txt`, and `vega-summary.md` are regenerated on every run; revert unintended changes.
