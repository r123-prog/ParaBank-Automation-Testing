# ParaBank UI automation

Java 17, Selenium 4, TestNG and Maven test framework for the public [ParaBank demo](https://parabank.parasoft.com/parabank/index.htm).

## Structure

| Location | Purpose |
| --- | --- |
| `src/main/java/com/parabank/config` | Runtime configuration |
| `src/test/java/com/parabank/base/BaseTest.java` | Browser setup, teardown and sleep helper |
| `src/main/java/com/parabank/pages` | Page Object Model and explicit waits |
| `src/test/java/com/parabank/tests` | Test classes, base classes and data providers |
| `target/surefire-reports` | TestNG results from Maven |

## Run

Install JDK 17 or newer and Chrome. The Maven wrapper downloads Maven on first use. Selenium Manager resolves ChromeDriver when needed and may require internet access.

```powershell
.\mvnw.cmd test
.\mvnw.cmd test "-Dgroups=smoke"
.\mvnw.cmd test "-Dgroups=regression"
.\mvnw.cmd test "-Dtest=LoginTest"
.\mvnw.cmd test "-Dheadless=true"
```

Chrome is the only browser and opens visibly by default. Use `-Dheadless=true` to hide the window. Tests start a fresh browser per test invocation.

## Configuration

System properties take precedence over environment variables.

| Property | Environment variable | Default |
| --- | --- | --- |
| `baseUrl` | `PARABANK_BASE_URL` | Public ParaBank index URL |
| `headless` | `PARABANK_HEADLESS` | `false` |
| `actionDelayMs` | `PARABANK_ACTION_DELAY_MS` | `2000` |
| `username` | `PARABANK_USERNAME` | `john` |
| `password` | `PARABANK_PASSWORD` | `demo` |
| `fromAccount` | `PARABANK_FROM_ACCOUNT` | Empty |
| `toAccount` | `PARABANK_TO_ACCOUNT` | Empty |
| `allowWrites` | `PARABANK_ALLOW_WRITES` | `false` |

Chrome pauses for 2 seconds after each click, text entry or selection. To slow it further, use

```powershell
.\mvnw.cmd test "-Dgroups=smoke" "-DactionDelayMs=4000"
```

For IntelliJ, add `-DactionDelayMs=4000` under the TestNG run configuration's VM options. Set it to `0` for no added delay.

The default login is `john` / `demo`. Override it with environment variables or system properties when using your own demo account. Use your own account for tests that change data.

```powershell
$env:PARABANK_USERNAME = "your-demo-username"
$env:PARABANK_PASSWORD = "your-demo-password"
.\mvnw.cmd test "-Dgroups=smoke"
```

## Test groups

| Group | Coverage |
| --- | --- |
| `smoke` | Login, lookup and registration forms, valid login and account overview |
| `regression` | Smoke checks and all additional scenarios below |

## Scenario coverage

| Scenario | Test method |
| --- | --- |
| Successful registration | `RegistrationTest.newCustomerCanLogInAndOut` |
| Existing username | `RegistrationTest.existingUsernameIsRejected` |
| Valid login | `AuthenticationTest.validCredentialsLogIn` |
| Invalid login | `LoginTest.invalidCredentialsAreRejected` |
| Logout | `AuthenticationTest.logoutReturnsToLogin` |
| Open checking / savings | `AccountManagementTest.openCheckingAccount` / `openSavingsAccount` |
| Account overview | `AccountTest.accountOverviewIsVisible` |
| Successful transfer | `AccountTest.transferBetweenOwnAccounts` |
| Negative / zero transfer | `TransferTest.negativeTransferIsRejected` / `zeroTransferIsRejected` |
| Sender / receiver balance | `TransferTest.senderBalanceDecreases` / `receiverBalanceIncreases` |
| Successful / empty bill payment | `BillPayTest.successfulBillPayment` / `emptyBillPaymentFieldsAreRejected` |
| Search by ID / date | `TransactionSearchTest.findTransactionById` / `findTransactionByDate` |
| Update contact information | `ProfileTest.updateContactInformation` |

TestNG descriptions record the requested priority and type. The transfer boundary tests expect rejection and unchanged balances. Transaction searches use an existing transaction from the configured source account.

Tests that change demo data skip unless `allowWrites` is enabled. Configure a demo customer and distinct account IDs belonging to that customer before running transfer tests. Account opening and bill payment require a source account. Balance tests each submit a separate 1.00 transfer. Profile testing attempts to restore the original phone number afterward. Use isolated demo accounts without concurrent activity.

```powershell
$env:PARABANK_FROM_ACCOUNT = "your-first-account-id"
$env:PARABANK_TO_ACCOUNT = "your-second-account-id"
.\mvnw.cmd test "-Dgroups=regression" "-DallowWrites=true"
```

Set `PARABANK_USERNAME` and `PARABANK_PASSWORD` to your own demo account before this command. It can create a customer and accounts, submit transfers and a bill payment, and update contact information on the demo site.

Use only synthetic customer data and accounts you control. The public demo may be unavailable or reset its data.

During verification, the public site returned an internal server error for invalid login attempts. The invalid-login tests report this as a failure because they expect the normal credential rejection message. Authenticated tests require your demo credentials.

## Framework conventions

The shared `BaseTest` contains the protected WebDriver, `@BeforeMethod setUp()`, `@AfterMethod tearDown()`, and a sleep helper. Setup opens the ParaBank homepage and sets a five-second implicit wait. Teardown quits the browser. Tests extend `BaseTest`. Account tests log in using the configured credentials.

`@Test` uses the `smoke` and `regression` groups. `@DataProvider` supplies invalid login and password confirmation cases. TestNG assertions live in tests. Page objects own locators and interactions and use explicit waits. Prefer explicit waits over the sleep helper.
