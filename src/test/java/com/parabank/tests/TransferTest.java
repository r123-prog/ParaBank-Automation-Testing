package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.TransferPage;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class TransferTest extends BaseTest {
    private record Accounts(AccountsPage page, String from, String to,
                            BigDecimal senderBalance, BigDecimal receiverBalance) {
    }

    private Accounts prepare() {
        String from = DemoSession.sourceAccount();
        String to = DemoSession.destinationAccount();
        AccountsPage page = DemoSession.logIn(driver);
        return new Accounts(page, from, to, page.balance(from), page.balance(to));
    }

    private TransferPage submit(Accounts accounts, String amount) {
        TransferPage transfer = accounts.page().openTransfer();
        transfer.transfer(amount, accounts.from(), accounts.to());
        return transfer;
    }

    private void successfulTransfer(Accounts accounts) {
        if (accounts.senderBalance().compareTo(BigDecimal.ONE) < 0)
            throw new SkipException("Source account needs at least 1.00");
        Assert.assertTrue(submit(accounts, "1.00").completed(), "Transfer should complete");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void negativeTransferIsRejected() {
        rejectedAmount("-1.00");
    }

    @Test(groups = "regression", description = "High - Boundary")
    public void zeroTransferIsRejected() {
        rejectedAmount("0.00");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void transferWithLettersIsRejected() {
        rejectedAmount("abc");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void transferWithSpecialCharactersIsRejected() {
        rejectedAmount("@#$");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void transferWithEmptyAmountIsRejected() {
        rejectedAmount("");
    }

    @Test(groups = "regression", description = "High - Negative")
    public void transferAboveAvailableBalanceIsRejected() {
        Accounts accounts = prepare();
        BigDecimal amount = accounts.senderBalance().max(BigDecimal.ZERO)
                .add(BigDecimal.ONE).setScale(2, RoundingMode.CEILING);
        rejectedAmount(accounts, amount.toPlainString());
    }

    private void rejectedAmount(String amount) {
        rejectedAmount(prepare(), amount);
    }

    private void rejectedAmount(Accounts accounts, String amount) {
        TransferPage transfer = submit(accounts, amount);
        Assert.assertFalse(transfer.completed(), "Transfer of " + amount + " should be rejected");
        String error = transfer.rejectionMessage();
        Assert.assertFalse(error.toLowerCase(java.util.Locale.ROOT).contains("internal error"),
                "A server error cannot confirm amount validation: " + error);
        accounts.page().openOverview();
        Assert.assertEquals(accounts.page().balance(accounts.from()).compareTo(accounts.senderBalance()), 0,
                "Sender balance should remain unchanged");
        Assert.assertEquals(accounts.page().balance(accounts.to()).compareTo(accounts.receiverBalance()), 0,
                "Receiver balance should remain unchanged");
    }

    @Test(groups = "regression", description = "High - Calculation")
    public void senderBalanceDecreases() {
        Accounts accounts = prepare();
        successfulTransfer(accounts);
        BigDecimal actual = accounts.page().openOverview().balance(accounts.from());
        Assert.assertEquals(actual.compareTo(accounts.senderBalance().subtract(BigDecimal.ONE)), 0,
                "Sender balance should decrease by 1.00");
    }

    @Test(groups = "regression", description = "High - Calculation")
    public void receiverBalanceIncreases() {
        Accounts accounts = prepare();
        successfulTransfer(accounts);
        BigDecimal actual = accounts.page().openOverview().balance(accounts.to());
        Assert.assertEquals(actual.compareTo(accounts.receiverBalance().add(BigDecimal.ONE)), 0,
                "Receiver balance should increase by 1.00");
    }
}
