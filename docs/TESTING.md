# Testing PlantUML

## Prerequisites

See the [Building page](BUILDING.md) and especially the paragraph [Building PlantUML with Gradle](BUILDING.md#building-plantuml-with-gradle).

## Running Tests

### Run all tests, for all licences

To run the tests included with the project, use the following command:

```sh
gradle test
```

### Run a specific test

You can run a specific test _(e.g. the `aTestClass` Class)_:
```sh
gradle test --tests aTestClass
```

### Run the Vega regression tests

Vega is the regression test suite of PlantUML. Each test is a `.puml` file in [test/resources/vega/](../src/test/resources/vega), and its output is usually compared with a reference file next to it. `gradle test` already includes these tests. To run only them, use:

```sh
gradle vegaJvm
```

See the [Vega README](../src/test/resources/vega/README.md) for how to generate the reference files of a new test.

## Contributing

After successfully building and testing the project, you are ready to start [contributing](../CONTRIBUTING.md) to PlantUML!
If you have any changes to contribute, please submit a pull request through the [PlantUML GitHub repository](https://github.com/plantuml/plantuml).


## Test Directory Architecture

- [test/java/](../src/test/java)
  - [com/plantuml/ubrex](../src/test/java/com/plantuml/ubrex)
  - [net/sourceforge/plantuml](../src/test/java/net/sourceforge/plantuml)
  - [nonreg](../src/test/java/nonreg)
  - [test/vega](../src/test/java/test/vega)
- [test/resources/vega/](../src/test/resources/vega)

```mermaid
%%{ init : { "flowchart" : { "curve" : "stepBefore" }}}%%
graph LR
T["test/"]
T -->|"Unit Test\n(of main/java/com/plantuml/ubrex)"| W["com/plantuml/ubrex"]
T -->|"Unit Test\n(of main/java/net/sourceforge/plantuml)"| U["net/sourceforge/plantuml"]
T -->|"Non-regression Test"| N[nonreg]
T -->|"Vega test runner"| V["test/vega"]
T -->|"Vega test files"| R["resources/vega"]
```

## Additional Resources

### Gradle
- site: [Gradle](https://gradle.org)
- doc: [Gradle User Guide](https://docs.gradle.org/current/userguide/userguide.html)
- src: [:octocat:Gradle](https://github.com/gradle/gradle) 

### Gradle Plugins
- site: [Gradle Plugins Search](https://plugins.gradle.org)
- A "gradle test logger plugin"
  - src: [:octocat:radarsh/gradle-test-logger-plugin](https://github.com/radarsh/gradle-test-logger-plugin)

### JUnit
- site: [JUnit5](https://junit.org/junit5/)
- doc: [JUnit User Guide](https://junit.org/junit5/docs/current/user-guide/)
- src: [:octocat:JUnit-team](https://github.com/junit-team)

### JUnit extensions
- doc: [JUnit extensions](https://junit.org/junit5/docs/current/user-guide/#extensions)

### AssertJ
- doc: [AssertJ](https://assertj.github.io/doc/)
- src: [:octocat:AssertJ](https://github.com/assertj/assertj)

### Mockito
- site: [Mockito](https://site.mockito.org)
- doc: [Mockito doc.](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- src: [:octocat:Mockito](https://github.com/mockito/mockito)
