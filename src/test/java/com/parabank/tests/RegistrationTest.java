package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.LoginPage;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.RegistrationPage;
import com.parabank.config.TestConfig;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegistrationTest extends BaseTest {
    @Test(groups = {"smoke", "regression"})
    public void registrationFormIsVisible() {
        RegistrationPage registration = new LoginPage(driver).openRegistration();
        Assert.assertTrue(registration.isFormVisible(), "Registration form should be visible");
    }

    @Test(groups = "regression", dataProvider = "mismatchedPasswords", dataProviderClass = TestData.class)
    public void mismatchedPasswordsAreRejected(String password, String confirmation) {
        RegistrationPage registration = new LoginPage(driver).openRegistration();
        registration.submit(TestData.customer(password), confirmation);
        Assert.assertTrue(registration.passwordError().toLowerCase(java.util.Locale.ROOT).contains("match"),
                "Expected a password mismatch error");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void invalidSsnIsRejected() {
        RegistrationPage registration = new LoginPage(driver).openRegistration();
        RegistrationPage.Customer c = TestData.customer("TestPass123!");
        RegistrationPage.Customer invalid = new RegistrationPage.Customer(c.firstName(), c.lastName(),
                c.street(), c.city(), c.state(), c.zip(), c.phone(), "12A456789",
                c.username(), c.password());
        registration.submit(invalid, invalid.password());
        String error = registration.validationError().toLowerCase(java.util.Locale.ROOT);
        Assert.assertTrue(error.contains("ssn") || error.contains("social security"),
                "Expected an SSN validation error, received: " + error);
    }

    @Test(groups = "regression", description = "High - Negative")
    public void existingUsernameIsRejected() {
        // Confirm the configured username exists before submitting it again.
        DemoSession.logIn(driver).logout();
        RegistrationPage registration = new LoginPage(driver).openRegistration();
        RegistrationPage.Customer c = TestData.customer("TestPass123!");
        RegistrationPage.Customer duplicate = new RegistrationPage.Customer(c.firstName(), c.lastName(),
                c.street(), c.city(), c.state(), c.zip(), c.phone(), c.ssn(),
                TestConfig.username(), c.password());
        registration.submit(duplicate, duplicate.password());
        String error = registration.validationError();
        Assert.assertTrue(error.toLowerCase(java.util.Locale.ROOT).contains("username"),
                "Expected a username validation error, received: " + error);
    }

    @Test(groups = "regression", description = "High - Positive")
    public void newCustomerCanLogInAndOut() {
        RegistrationPage.Customer customer = TestData.customer("TestPass123!");
        RegistrationPage registration = new LoginPage(driver).openRegistration();
        registration.submit(customer, customer.password());
        Assert.assertTrue(registration.successHeading().toLowerCase(java.util.Locale.ROOT).contains("created successfully"),
                "Registration should succeed");
        new AccountsPage(driver).logout();
        LoginPage login = new LoginPage(driver).open();
        login.login(customer.username(), customer.password());
        AccountsPage accounts = new AccountsPage(driver);
        Assert.assertTrue(accounts.isOverviewVisible(),
                "New customer should see account overview");
        accounts.logout();
        Assert.assertTrue(login.isLoginVisible(), "Logout should return to login");
    }
}
