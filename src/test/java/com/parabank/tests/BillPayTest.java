package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.BillPayPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BillPayTest extends BaseTest {
    @Test(groups = "regression", description = "High - Positive")
    public void successfulBillPayment() {
        DemoSession.requireWrites();
        String from = DemoSession.sourceAccount();
        AccountsPage accounts = DemoSession.logIn(driver);
        BillPayPage billPay = accounts.openBillPay();
        BillPayPage.Payee payee = new BillPayPage.Payee("Demo Utility", "123 Example Street",
                "Boston", "MA", "02110", "5551234567", "123456789");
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
}
