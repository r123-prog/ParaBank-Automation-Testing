package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {
    @Test(groups = {"smoke", "regression"})
    public void loginFormIsVisible() {
        LoginPage login = new LoginPage(driver);
        Assert.assertTrue(login.isLoginVisible(), "Login form should be visible");
    }

    @Test(groups = "regression", description = "High - Negative", dataProvider = "invalidLogins", dataProviderClass = TestData.class)
    public void invalidCredentialsAreRejected(String username, String password) {
        LoginPage login = new LoginPage(driver);
        login.login(username, password);
        String message = login.errorMessage();
        Assert.assertTrue(message.toLowerCase(java.util.Locale.ROOT).contains("could not be verified"),
                "Expected invalid credentials message, received: " + message);
    }

    @Test(groups = {"smoke", "regression"})
    public void forgotLoginOpensLookup() {
        Assert.assertTrue(new LoginPage(driver).openLookup().isFormVisible(),
                "Lookup form should be visible");
    }
}
