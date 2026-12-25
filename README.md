# ParaBank UI automation

Java UI tests for the public [ParaBank demo](https://parabank.parasoft.com/parabank/index.htm), using Selenium WebDriver, TestNG, Maven and the Page Object Model.

## Requirements

- JDK 17 or newer
- Google Chrome
- Internet access to ParaBank and, when needed, to download Maven, dependencies and ChromeDriver

The Maven wrapper is included. Selenium Manager resolves ChromeDriver when needed.

## Run tests

Run these commands from the project root in PowerShell.

```powershell
.\mvnw.cmd test
.\mvnw.cmd test "-Dgroups=smoke"
.\mvnw.cmd test "-Dgroups=regression"
.\mvnw.cmd test "-Dtest=AccountManagementTest"
```

To run one method:

```powershell
.\mvnw.cmd test "-Dtest=AccountManagementTest#openCheckingAccount"
```

Chrome opens visibly by default. For headless execution:

```powershell
.\mvnw.cmd test "-Dheadless=true"
```

In IntelliJ, run a test class or method using TestNG. Put system properties such as `-Dheadless=true` in the run configuration's **VM options**.

Maven reports are written to `target/surefire-reports`.

## Configuration

`TestConfig` reads system properties first, then environment variables, then the defaults below.

| System property | Environment variable | Default |
| --- | --- | --- |
| `baseUrl` | `PARABANK_BASE_URL` | ParaBank index URL |
| `username` | `PARABANK_USERNAME` | `parasoft` |
| `password` | `PARABANK_PASSWORD` | `demo` |
| `headless` | `PARABANK_HEADLESS` | `false` |
| `actionDelayMs` | `PARABANK_ACTION_DELAY_MS` | `2000` |

To watch the actions more slowly, increase the delay in milliseconds. Set it to `0` to remove the added pause. The delay applies after clicks, text entry and selections in `BasePage`.

```powershell
.\mvnw.cmd test "-Dgroups=smoke" "-DactionDelayMs=4000"
```

### Demo accounts

Use a demo customer you control for tests that change data. Set credentials for the current PowerShell session if needed.

```powershell
$env:PARABANK_USERNAME = "your-demo-username"
$env:PARABANK_PASSWORD = "your-demo-password"
```

The source account is fixed to `13455` in `TestConfig.SOURCE_ACCOUNT`. The destination is fixed to `23112` in `DemoSession.destinationAccount()`. Both must exist under the configured customer for transfer tests. Update these values in the code if you use different accounts. The source needs sufficient funds for successful transfers and payments.

Regression tests can create customers and accounts, transfer money, pay a bill and update contact information. The profile test attempts to restore the original phone number. Use synthetic data and avoid running against accounts with concurrent activity. The public demo may be unavailable or reset its data.

## Project structure

| Location | Purpose |
| --- | --- |
| `src/main/java/com/parabank/config` | Runtime settings and source account ID |
| `src/main/java/com/parabank/pages` | Page objects, locators, interactions and waits |
| `src/test/java/com/parabank/base/BaseTest.java` | Chrome setup and teardown |
| `src/test/java/com/parabank/tests` | Test classes, shared login and account helpers, and data providers |

Each test invocation gets a fresh Chrome session through `@BeforeMethod` and `@AfterMethod`. `BasePage` uses explicit waits, and the test classes contain TestNG assertions. `TestData` supplies invalid login and mismatched password cases through `@DataProvider`.

## Test groups

- `smoke` checks the login, lookup and registration forms, valid login and account overview.
- `regression` includes the smoke checks and the additional scenarios below.

## Test coverage

| Test class | Scenarios |
| --- | --- |
| `LoginTest` | Login form, invalid credentials, forgot-login lookup form |
| `AuthenticationTest` | Valid login, logout, account overview access after logout |
| `RegistrationTest` | Registration form, mismatched passwords, invalid SSN, existing username, new customer login and logout |
| `AccountTest` | Account overview, transfer between accounts |
| `AccountManagementTest` | Open checking and savings accounts |
| `TransferTest` | Reject negative, zero, alphabetic, special-character, empty and over-balance amounts, verify sender and receiver balances |
| `BillPayTest` | Successful payment, empty required fields, invalid payee account and non-numeric ZIP |
| `TransactionSearchTest` | Find a transaction by ID and date |
| `ProfileTest` | Update and restore the contact phone number |

Transfer balance tests each submit a separate 1.00 transfer. The over-balance test reads the source balance and attempts a transfer of that balance plus 1.00. Tests may be skipped when a required precondition is missing, such as sufficient source funds or an existing transaction for search. If a test fails, check the TestNG error, account IDs, credentials and demo site availability.

Negative tests assert the expected rejection. The demo may accept some inputs or return a server error, so a failure can indicate that the site does not enforce the expected validation. Run against a demo customer you control because accepted submissions can change data.

The compact test case list is available in [ParaBank Test Cases](outputs/01a2ad24-9780-7af1-b6ed-9babb021afa3/ParaBank-Test-Case-Summary.xlsx).
