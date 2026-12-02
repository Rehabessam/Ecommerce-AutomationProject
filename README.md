# Selenium Automation Framework

This repository contains a Java 25, Maven-based Selenium framework for the Automation Exercise website. It uses TestNG for test execution, Page Objects for UI interactions, REST Assured for account API calls, and Allure plus Log4j2 for reporting and logs.

## Project layout

- `src/main/java/com/automationexercises/drivers`: browser factories, `GUIDriver`, and UI test markers.
- `src/main/java/com/automationexercises/pages`: page objects and the shared navigation component.
- `src/main/java/com/automationexercises/utils/actions`: Selenium actions and waits.
- `src/main/java/com/automationexercises/validations`: hard and soft assertions.
- `src/main/java/com/automationexercises/apis`: REST Assured request builder and user-management client.
- `src/main/java/com/automationexercises/media`: screenshots and FFmpeg screen recordings.
- `src/main/java/com/automationexercises/utils`: property/JSON/Excel readers, logging, OS, time, and report helpers.
- `src/test/java/com/automationexercises/test/ui`: UI suites.
- `src/test/java/com/automationexercises/test/api`: API tests.
- `src/test/resources/test-data`: JSON test data.
- `Test Runner`: TestNG suite XML files selected by Maven properties/profiles.
- `test-output`: generated reports, logs, screenshots, recordings, downloads, and Maven build output.

## Configuration

`PropertyReader` loads all `.properties` files under `src/main/resources` into JVM system properties at the start of TestNG execution. Existing JVM properties take precedence over values from files.

| File | Purpose |
| --- | --- |
| `environment.properties` | Web and API base URLs |
| `webapp.properties` | Browser selection and execution type (`Local`, `LocalHeadless`, or `Remote`) |
| `seleniumGrid.properties` | Remote WebDriver host and port |
| `waits.properties` | Default explicit wait in seconds |
| `video.properties` | Recording enablement, output folder, frame rate, and FFmpeg path |
| `allure.properties` | Allure output location and whether to open the report after execution |
| `log4j2.properties` | Console and file logging |
| `db.properties` | Reserved database settings; currently blank and unused by the framework |

For CI or another machine, override JVM properties as needed, for example `-DbrowserType=Chrome` or `-DexecutionType=LocalHeadless`. Remote mode expects a Selenium Grid at the configured host and port. Local screen recording currently uses FFmpeg with Windows desktop capture (`gdigrab`), so the configured recording path and capture method are machine-specific.

## Running tests

The Maven default suite is `Test Runner/InvoiceTest.xml` (the end-to-end invoice scenario).

```powershell
mvn test
mvn test -PRegistrationTestingProfile
```

The registration profile selects `Test Runner/RegisterTest.xml`. The `E2ETestingProfile` selects the invoice suite, which is also the default. To select another existing suite, override the Maven property:

```powershell
mvn test -DsuiteXmlFile="Test Runner/LoginTest.xml"
```

Available suite files include `AccountSessionTest.xml`, `AdditionalUITest.xml`, `AllTests.xml`, `AuthenticationAPITest.xml`, `CartTest.xml`, `CheckoutTest.xml`, `InvoiceTest.xml`, `LoginTest.xml`, `ParallelAPITests.xml`, `ParallelAllTests.xml`, `ParallelUISafeTests.xml`, `ParallelUITests.xml`, `PaymentTest.xml`, `PaymentValidationTest.xml`, `ProductDetailsTest.xml`, `ProductsTest.xml`, `RegisterAPITest.xml`, `RegisterTest.xml`, `SequentialUICommerceTests.xml`, and `UserManagementNegativeAPITest.xml`.

Run the full regression across all suites with:

```powershell
mvn "-DsuiteXmlFile=Test Runner/AllTests.xml" test
```

Parallel execution is available for API tests and selected independent UI tests. The UI runner uses two browser workers for product details, product search, contact form, and test cases navigation. Account creation/deletion and shop/cart/checkout/payment/invoice flows run sequentially because parallel API mutations were rate-limited by the target service and concurrent shop activity caused intermittent ad/cart interactions. Screen recording is disabled for the parallel phase because a desktop recording cannot be attributed reliably to one of two concurrent browsers:

```powershell
mvn "-DsuiteXmlFile=Test Runner/ParallelAPITests.xml" test
mvn "-DsuiteXmlFile=Test Runner/ParallelUITests.xml" test
mvn "-DsuiteXmlFile=Test Runner/ParallelAllTests.xml" test
```

`ParallelAllTests.xml` runs the API suites in parallel, then the UI runner: selected independent UI methods use two browser workers, while account mutations and shop/cart/checkout/payment/invoice flows run sequentially. The fully sequential `AllTests.xml` remains available as the reference regression run.

## Execution and reporting notes

- UI suites marked with `@UITest` are eligible for screenshots and screen recording. Recording also requires `recordTests=true` and local execution.
- Test setup and teardown are defined in the individual test classes. Some end-to-end tests depend on earlier methods in the same class and share a browser session.
- The TestNG listener cleans selected output folders at execution start, then generates Allure reports at execution finish. Do not treat existing `test-output` files as source code or as proof of a current run.
- The Allure binary manager may resolve/download the latest Allure CLI, which can require network access when the binary is not available locally.

## Current scope

Implemented coverage includes login and duplicate-registration errors, logout and account deletion, product search/details/review, cart details/removal/quantity, checkout address checks, successful payment and empty-payment validation, invoice download, contact form submission, test cases page navigation, and positive/negative authentication and user-management API scenarios. See the UI and API test classes for the exact implemented scenarios.
