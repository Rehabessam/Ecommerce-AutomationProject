# Selenium Automation Framework

A Java 25, Maven-based test automation framework for the [Automation Exercise](https://www.automationexercise.com/) website.

The framework uses Selenium WebDriver for UI automation, TestNG for test execution, REST Assured for API testing, and Allure and Log4j2 for reporting and logging.

## Project Layout

```text
src/main/java/com/automationexercises/
├── drivers/       Browser factories, GUIDriver, and UI test markers
├── pages/         Page Objects and shared navigation component
├── utils/
│   └── actions/   Selenium actions and waits
├── validations/   Hard and soft assertions
├── apis/          REST Assured request builder and user-management client
├── media/         Screenshots and FFmpeg screen recordings
└── utils/         Property, JSON, and Excel readers; logging, OS, time, and report helpers

src/test/java/com/automationexercises/test/
├── ui/            UI test suites
└── api/           API tests

src/test/resources/
└── test-data/     JSON test data

Test Runner/       TestNG suite XML files selected by Maven properties or profiles

Jenkinsfile        Jenkins CI pipeline definition
```

## Configuration

`PropertyReader` loads `.properties` files under `src/main/resources` into JVM system properties at the start of TestNG execution. Existing JVM properties take precedence over values loaded from files.

| Configuration file | Purpose |
|---|---|
| `environment.properties` | Web and API base URLs |
| `webapp.properties` | Browser selection and execution type (`Local`, `LocalHeadless`, or `Remote`) |
| `seleniumGrid.properties` | Remote WebDriver host and port |
| `waits.properties` | Default explicit wait in seconds |
| `video.properties` | Recording enablement, output folder, frame rate, and FFmpeg path |
| `allure.properties` | Allure output location and whether to open the report after execution |
| `log4j2.properties` | Console and file logging |
| `db.properties` | Reserved database settings; currently blank and unused by the framework |

For CI or another machine, override JVM properties as needed. For example:

```bash
mvn test -DbrowserType=Chrome -DexecutionType=LocalHeadless
```

Remote execution expects a Selenium Grid at the configured host and port.

Local screen recording currently uses FFmpeg with Windows desktop capture (`gdigrab`), so the configured recording path and capture method are machine-specific.

## Running Tests

### Default Suite

The Maven default suite is `Test Runner/InvoiceTest.xml`, which runs the end-to-end invoice scenario.

```bash
mvn test
```

### Registration Profile

The registration profile selects `Test Runner/RegisterTest.xml`.

```bash
mvn test -PRegistrationTestingProfile
```

### End-to-End Profile

The `E2ETestingProfile` selects the invoice suite, which is also the default.

```bash
mvn test -PE2ETestingProfile
```

### Run a Specific Suite

Override the Maven `suiteXmlFile` property to select another existing suite.

```bash
mvn test "-DsuiteXmlFile=Test Runner/LoginTest.xml"
```

Available suite files:

- `AccountSessionTest.xml`
- `AdditionalUITest.xml`
- `AllTests.xml`
- `AuthenticationAPITest.xml`
- `CartTest.xml`
- `CheckoutTest.xml`
- `InvoiceTest.xml`
- `JenkinsTestSuite.xml`
- `LoginTest.xml`
- `ParallelAPITests.xml`
- `ParallelAllTests.xml`
- `ParallelUISafeTests.xml`
- `ParallelUITests.xml`
- `PaymentTest.xml`
- `PaymentValidationTest.xml`
- `ProductDetailsTest.xml`
- `ProductsTest.xml`
- `RegisterAPITest.xml`
- `RegisterTest.xml`
- `SequentialUICommerceTests.xml`
- `UserManagementNegativeAPITest.xml`

### Full Regression

Run the full sequential regression using `AllTests.xml`:

```bash
mvn test "-DsuiteXmlFile=Test Runner/AllTests.xml"
```

### Parallel Execution

Parallel execution is available for API tests and selected independent UI tests.

The UI runner uses two browser workers for product details, product search, contact form, and test cases navigation. Account creation and deletion, as well as shop, cart, checkout, payment, and invoice flows, run sequentially because parallel API mutations were rate-limited by the target service and concurrent shop activity caused intermittent ad/cart interactions.

Screen recording is disabled for the parallel phase because a desktop recording cannot be reliably attributed to one of two concurrent browsers.

Run the parallel API suite:

```bash
mvn test "-DsuiteXmlFile=Test Runner/ParallelAPITests.xml"
```

Run the parallel UI suite:

```bash
mvn test "-DsuiteXmlFile=Test Runner/ParallelUITests.xml"
```

Run the combined parallel suite:

```bash
mvn test "-DsuiteXmlFile=Test Runner/ParallelAllTests.xml"
```

`ParallelAllTests.xml` runs the API suites in parallel, followed by the UI runner. Selected independent UI methods use two browser workers, while account mutations and shop, cart, checkout, payment, and invoice flows run sequentially.

The fully sequential `AllTests.xml` remains available as the reference regression run.

## Jenkins CI Pipeline

The project is integrated with Jenkins to automate selected UI and API test execution through a CI pipeline.

### Pipeline Configuration

| Component | Configuration |
|---|---|
| CI Server | Jenkins |
| Source Control | GitHub |
| Repository | `Rehabessam/Ecommerce-AutomationProject` |
| Build Tool | Maven 3.10.0 |
| Java Version | Java 25 |
| Browser | Microsoft Edge |
| Execution Mode | LocalHeadless |
| Test Framework | TestNG |
| Test Suite | `Test Runner/JenkinsTestSuite.xml` |
| Reporting | Allure |

### Pipeline Workflow

1. Check out the latest source code from GitHub.
2. Verify the Java, Maven, and Git environment.
3. Execute the selected TestNG suite using Maven.
4. Generate test execution reports.
5. Archive generated reports and build artifacts.

### Selected Jenkins Test Coverage

The dedicated `JenkinsTestSuite.xml` executes 10 selected test cases:

| Test Group | Test Cases |
|---|---:|
| Login UI Tests | 3 |
| Registration UI Tests | 2 |
| Authentication API Tests | 2 |
| User Management API Tests | 2 |
| Registration API Tests | 1 |
| **Total** | **10** |

### Verified Jenkins Execution

The verified Jenkins execution completed successfully:

- **Build Status:** Success
- **Total Test Cases:** 10
- **Passed:** 10
- **Failed:** 0

The dedicated Jenkins suite keeps CI test selection separate from the full regression and parallel test suites.

## Execution and Reporting Notes

- UI suites marked with `@UITest` are eligible for screenshots and screen recording.
- Recording also requires `recordTests=true` and local execution.
- Test setup and teardown are defined in the individual test classes.
- Some end-to-end tests depend on earlier methods in the same class and share a browser session.
- The TestNG listener cleans selected output folders at execution start, then generates Allure reports at execution finish.
- Generated reports and test artifacts are local execution outputs; they should not be treated as source code or as proof of a current test run.
- The Allure binary manager may resolve or download the latest Allure CLI, which can require network access when the binary is not available locally.

## Current Scope

Implemented coverage includes:

- Login and duplicate-registration errors
- Logout and account deletion
- Product search, product details, and product review
- Cart details, item removal, and quantity
- Checkout address checks
- Successful payment and empty-payment validation
- Invoice download
- Contact form submission
- Test cases page navigation
- Positive and negative authentication and user-management API scenarios

Refer to the UI and API test classes for the exact implemented scenarios.

## AI-Assisted Test Design

ChatGPT and OpenAI Codex were used to review the existing core test coverage and suggest additional test scenarios.

I evaluated the suggestions, selected the scenarios relevant to the application and project scope, and incorporated the appropriate cases into the test suite.

The final test selection and implementation were reviewed and validated by me.

## Allure Test Report

The framework generates Allure reports to provide a clear overview of test execution results, test suites, execution trends, and environment details.

The report helps analyze test execution, identify failures, and review test results.