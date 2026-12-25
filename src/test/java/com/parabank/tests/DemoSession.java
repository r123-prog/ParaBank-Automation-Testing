package com.parabank.tests;

import com.parabank.config.TestConfig;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;

final class DemoSession {
    private DemoSession() {}

    static void requireWrites() {
        if (!TestConfig.writesEnabled()) throw new SkipException("Set allowWrites=true for tests that change demo data");
    }

    static AccountsPage logIn(WebDriver driver) {
        if (TestConfig.username().isBlank() || TestConfig.password().isBlank()) {
            throw new SkipException("Set PARABANK_USERNAME and PARABANK_PASSWORD");
        }
        return new LoginPage(driver).loginAndOpenAccounts(TestConfig.username(), TestConfig.password());
    }

    static String sourceAccount() {
        return accountId("fromAccount", "PARABANK_FROM_ACCOUNT");
    }

    static String destinationAccount() {
        String to = accountId("toAccount", "PARABANK_TO_ACCOUNT");
        if (to.equals(sourceAccount())) throw new SkipException("Configure two distinct account IDs");
        return to;
    }

    private static String accountId(String property, String environment) {
        String id = TestConfig.value(property, environment, "");
        if (!id.matches("\\d+")) throw new SkipException("Set " + environment + " to a numeric demo account ID");
        return id;
    }
}
