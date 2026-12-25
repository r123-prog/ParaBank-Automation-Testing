package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.BillPayPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BillPayTest extends BaseTest {
    @Test(groups = "regression", description = "High - Positive")
    public void successfulBillPayment() {
        String from = DemoSession.sourceAccount();
        AccountsPage accounts = DemoSession.logIn(driver);
        BillPayPage billPay = accounts.openBillPay();
        BillPayPage.Payee payee = new BillPayPage.Payee("John", "123 NewYork",
                "Boston", "MA", "02110", "5551234567", "23112");
        billPay.submit(payee, "1.00", from);
        String confirmation = billPay.confirmation();
        Assert.assertTrue(confirmation.contains("Bill Payment Complete") && confirmation.contains(payee.name()),
                "Payment confirmation should identify the payee");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void emptyBillPaymentFieldsAreRejected() {
        BillPayPage billPay = DemoSession.logIn(driver).openBillPay();
        billPay.send();
        Assert.assertFalse(billPay.requiredNameError().isBlank(), "Payee name should be required");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void invalidPayeeAccountIsRejected() {
        BillPayPage billPay = DemoSession.logIn(driver).openBillPay();
        BillPayPage.Payee payee = new BillPayPage.Payee("John", "123 New York",
                "Boston", "MA", "02110", "5551234567", "ABC123");
        billPay.submit(payee, "1.00", DemoSession.sourceAccount());
        Assert.assertFalse(billPay.validationMessage().isBlank(), "Invalid payee account should be rejected");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void nonNumericZipIsRejected() {
        BillPayPage billPay = DemoSession.logIn(driver).openBillPay();
        BillPayPage.Payee payee = new BillPayPage.Payee("John", "123 New York",
                "Boston", "MA", "ABCDE", "5551234567", DemoSession.destinationAccount());
        billPay.submit(payee, "1.00", DemoSession.sourceAccount());
        Assert.assertFalse(billPay.validationMessage().isBlank(), "Non-numeric ZIP should be rejected");
    }
}
