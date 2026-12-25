package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.OpenAccountPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AccountManagementTest extends BaseTest {
    @Test(groups = "regression", description = "High - Positive")
    public void openCheckingAccount() { openAccount("CHECKING"); }

    @Test(groups = "regression", description = "High - Positive")
    public void openSavingsAccount() { openAccount("SAVINGS"); }

    private void openAccount(String type) {
        DemoSession.requireWrites();
        String fundingAccount = DemoSession.sourceAccount();
        AccountsPage accounts = DemoSession.logIn(driver);
        OpenAccountPage page = accounts.openNewAccount();
        String newId = page.open(type, fundingAccount);
        Assert.assertTrue(newId.matches("\\d+"), "A new account ID should be displayed");
        Assert.assertTrue(page.confirmation().contains("Account Opened"), "Account opening should be confirmed");
        Assert.assertTrue(accounts.openOverview().balance(newId) != null, "New account should appear in overview");
    }
}
