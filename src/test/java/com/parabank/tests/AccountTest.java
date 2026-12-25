package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.config.TestConfig;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.TransferPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class AccountTest extends BaseTest {
    private void logIn() {
        if (TestConfig.username().isBlank() || TestConfig.password().isBlank()) {
            throw new SkipException("Set PARABANK_USERNAME and PARABANK_PASSWORD to run account tests");
        }
        DemoSession.logIn(driver);
    }

    @Test(groups = {"smoke", "regression"}, description = "High - Functional")
    public void accountOverviewIsVisible() {
        logIn();
        Assert.assertTrue(new AccountsPage(driver).isOverviewVisible(), "Account overview should be visible");
    }

    @Test(groups = "regression", description = "High - Positive")
    public void transferBetweenOwnAccounts() {
        if (!TestConfig.writesEnabled()) throw new SkipException("Set allowWrites=true to transfer funds");
        String from = TestConfig.value("fromAccount", "PARABANK_FROM_ACCOUNT", "");
        String to = TestConfig.value("toAccount", "PARABANK_TO_ACCOUNT", "");
        if (from.isBlank() || to.isBlank() || from.equals(to)) {
            throw new SkipException("Set distinct PARABANK_FROM_ACCOUNT and PARABANK_TO_ACCOUNT values");
        }
        logIn();
        TransferPage transfer = new AccountsPage(driver).openTransfer();
        transfer.transfer("1.00", from, to);
        Assert.assertTrue(transfer.confirmation().contains("Transfer Complete"), "Transfer should complete");
    }
}
