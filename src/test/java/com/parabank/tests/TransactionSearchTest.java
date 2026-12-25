package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.AccountActivityPage.Transaction;
import com.parabank.pages.AccountsPage;
import com.parabank.pages.TransactionsPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class TransactionSearchTest extends BaseTest {
    private Transaction existingTransaction(AccountsPage accounts, String account) {
        return accounts.openActivity(account).firstTransaction()
                .orElseThrow(() -> new SkipException("Configured account has no transactions to search"));
    }

    @Test(groups = "regression", description = "Medium - Functional")
    public void findTransactionById() {
        String account = DemoSession.sourceAccount();
        AccountsPage accounts = DemoSession.logIn(driver);
        Transaction transaction = existingTransaction(accounts, account);
        TransactionsPage search = accounts.openOverview().openFindTransactions();
        search.findById(account, transaction.id());
        Assert.assertTrue(search.containsTransaction(transaction.id()), "Search should return the transaction ID");
    }

    @Test(groups = "regression", description = "Medium - Functional")
    public void findTransactionByDate() {
        String account = DemoSession.sourceAccount();
        AccountsPage accounts = DemoSession.logIn(driver);
        Transaction transaction = existingTransaction(accounts, account);
        TransactionsPage search = accounts.openOverview().openFindTransactions();
        search.findByDate(account, transaction.date());
        Assert.assertTrue(search.containsTransaction(transaction.id()), "Date search should include the transaction");
    }
}
