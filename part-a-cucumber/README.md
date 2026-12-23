# Part A — Cucumber BDD: Shopping Cart

CSE482 Automated Software Testing — Lab Project, Part A.
Behaviour Driven Development of a small `shop.Cart` system using **Java 17+, Maven,
Cucumber 7 and JUnit 5**. No Spring, database or browser is used.

## System under test

`shop.Cart` implements the brief's rules:

| Area | Rule |
|------|------|
| Catalogue | Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item. |
| Adding | Quantity ≥ 1 (`Quantity must be at least 1`); adding an existing item increases its quantity; over 10 is refused (`Cannot have more than 10 of an item`). |
| Discount codes | `SAVE10` → 10% off any subtotal. `SAVE20` → 20% off when the subtotal is $100 or more. Any other code → `Invalid code`. |
| Shipping | $5, free when the discounted subtotal is $50 or more; $0 on an empty cart. |

## Project layout

```
part-a-cucumber/
├── pom.xml
├── README.md
└── src
    ├── main/java/shop/
    │   ├── Cart.java            # business logic (system under test)
    │   └── CartException.java   # thrown for the three error rules
    └── test
        ├── java/shop/
        │   ├── RunCucumberTest.java     # @Suite runner (JUnit Platform + Cucumber)
        │   ├── World.java               # shared state (picocontainer)
        │   ├── CartSteps.java           # step definitions + hooks
        │   └── CartParameterTypes.java  # custom {money} parameter type
        └── resources/
            ├── features/cart.feature    # Gherkin specifications
            └── junit-platform.properties
```

## How to run

```bash
# Run the whole suite (downloads dependencies on first run)
mvn test
```

The report plugins write to `target/cucumber-report/`:

- `cucumber.html` — HTML report (commit this into the repo after running)
- `cucumber.json` — JSON report

### Run scenarios by tag (Task 2E)

```bash
mvn test -Dcucumber.filter.tags="@smoke"                 # only smoke tests
mvn test -Dcucumber.filter.tags="@regression"            # full regression set
mvn test -Dcucumber.filter.tags="@negative"              # only negative tests
mvn test -Dcucumber.filter.tags="not @negative"          # exclude the negatives
mvn test -Dcucumber.filter.tags="@regression and not @negative"
```

### Undefined-step snippets (Task 1C)

Before implementing the steps, run `mvn test` against the feature file with no step
definitions. Cucumber prints `@Given/@When/@Then` snippets for every undefined step —
screenshot that output for the report.

## How the brief's tasks are covered

| Task | Where |
|------|-------|
| 1A Setup + runner | `pom.xml`, `RunCucumberTest.java` (`@Suite`, `@IncludeEngines("cucumber")`, `@SelectClasspathResource("features")`) |
| 1B Feature file (6+ scenarios) | `cart.feature` — add one, add twice, remove, empty total $0, mixed subtotal, shipping charged/free |
| 1C Step definitions | `CartSteps.java` — `{string}`, `{int}`, `{double}` expressions, state in fields, 8+ reused steps |
| 1D Implementation | `Cart.java`, logic kept out of step classes |
| 1E Negative scenarios (3) | quantity 0, eleventh unit, item absent after removal |
| 2A Background + Scenario Outline | `Background` + `Scenario Outline` with a 7-row Examples table |
| 2B DataTable (`asMaps()`) | "the customer adds these items" step |
| 2C Custom `@ParameterType` | `{money}` in `CartParameterTypes.java`, used in 4 Then steps |
| 2D Hooks | `@Before`, `@After`, `@AfterStep` (logs on failure using the `Scenario` object) |
| 2E Tags + config | `@smoke`, `@regression`, `@negative`; defaults in `junit-platform.properties` |
| 2F Reporting | `cucumber.plugin` → HTML + JSON |
| 2G Shared state + expected errors | `World` injected by `cucumber-picocontainer`; all three error messages checked |

## Reusable steps

`CartSteps.java` defines 18 steps; the following are reused across many scenarios
(well over the required 8): *an empty cart*, *I add a {string}*, *I add {int} {string}*,
*I apply the code {string}*, *I remove the {string}*, *the subtotal should be {money}*,
*the discounted subtotal should be {money}*, *the shipping should be {money}*,
*the total should be {money}*, *the cart should contain {int} {string}*,
*it should be rejected with {string}*.
