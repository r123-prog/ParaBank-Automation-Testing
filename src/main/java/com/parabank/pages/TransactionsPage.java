package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class TransactionsPage extends BasePage {
    public TransactionsPage(WebDriver driver) { super(driver); }

    public void findById(String account, String transactionId) {
        new Select(visible(By.id("accountId"))).selectByValue(account);
        type(By.id("transactionId"), transactionId);
        click(By.id("findById"));
    }

    public void findByDate(String account, String date) {
        new Select(visible(By.id("accountId"))).selectByValue(account);
        type(By.id("transactionDate"), date);
        click(By.id("findByDate"));
    }

    public boolean containsTransaction(String id) {
        if (!id.matches("\\d+")) throw new IllegalArgumentException("Transaction ID must be numeric");
        return displayed(By.cssSelector("#transactionTable a[href$='transaction.htm?id=" + id + "']"));
    }
}
