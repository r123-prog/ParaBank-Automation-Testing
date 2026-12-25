package com.parabank.tests;

import com.parabank.pages.RegistrationPage.Customer;

import java.util.UUID;

import org.testng.annotations.DataProvider;

public final class TestData {
    private TestData() {
    }

    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        String id = UUID.randomUUID().toString();
        return new Object[][]{
                {"missing-" + id, "InvalidPass123!"},
                {"unknown-" + id, "AnotherPass456!"}
        };
    }

    @DataProvider(name = "mismatchedPasswords")
    public static Object[][] mismatchedPasswords() {
        return new Object[][]{
                {"TestPass123!", "DifferentPass123!"},
                {"TestPass456!", "TestPass457!"}
        };
    }

    public static Customer customer(String password) {
        return new Customer("Alex", "Tester", "123 Example Street", "Boston", "MA",
                "02110", "5551234567", String.valueOf(100000000 + new java.security.SecureRandom().nextInt(900000000)),
                "qa" + UUID.randomUUID().toString().replace("-", "").substring(0, 14), password);
    }
}
