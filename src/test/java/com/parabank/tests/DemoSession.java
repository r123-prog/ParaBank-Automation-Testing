package com.parabank.tests;

import com.parabank.config.TestConfig;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;

final class DemoSession {
    private DemoSession() {
    }

    static AccountsPage logIn(WebDriver driver) {
        if (TestConfig.username().isBlank() || TestConfig.password().isBlank()) {
            throw new SkipException("Set PARABANK_USERNAME and PARABANK_PASSWORD");
        }
        return new LoginPage(driver).loginAndOpenAccounts(TestConfig.username(), TestConfig.password());
    }

    static String sourceAccount() {
        return TestConfig.SOURCE_ACCOUNT;
    }

    static String destinationAccount() {
        return "23112";
    }
}
