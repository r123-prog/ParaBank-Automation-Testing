package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthenticationTest extends BaseTest {
    @Test(groups = {"smoke", "regression"}, description = "High - Positive")
    public void validCredentialsLogIn() {
        AccountsPage accounts = DemoSession.logIn(driver);
        Assert.assertTrue(accounts.isOverviewVisible(), "Valid credentials should open the account overview");
    }

    @Test(groups = "regression", description = "High - Functional")
    public void logoutReturnsToLogin() {
        DemoSession.logIn(driver).logout();
        Assert.assertTrue(new LoginPage(driver).isLoginVisible(), "Logout should return to the login form");
    }
}
