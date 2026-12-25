package com.parabank.pages;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AccountsPage extends BasePage {
    public AccountsPage(WebDriver driver) { super(driver); }

    public boolean isOverviewVisible() {
        wait.withMessage(() -> "Account overview did not appear. Current URL: " + driver.getCurrentUrl());
        return wait.until(d -> {
            for (WebElement error : d.findElements(By.cssSelector("#rightPanel .error"))) {
                if (error.isDisplayed() && !error.getText().isBlank())
                    throw new IllegalStateException("ParaBank account overview failed: " + error.getText().trim());
            }
            return d.findElements(By.id("accountTable")).stream().anyMatch(WebElement::isDisplayed);
        });
    }

    public TransferPage openTransfer() {
        click(By.linkText("Transfer Funds"));
        return new TransferPage(driver);
    }

    public void logout() { click(By.linkText("Log Out")); }

    private By accountLink(String id) {
        if (!id.matches("\\d+")) throw new IllegalArgumentException("Account ID must be numeric");
        return By.xpath("//table[@id='accountTable']//a[normalize-space()='" + id + "']");
    }

    public BigDecimal balance(String id) {
        String amount = visible(accountLink(id)).findElement(By.xpath("ancestor::tr/td[2]")).getText();
        return new BigDecimal(amount.replaceAll("[^0-9.-]", ""));
    }

    public AccountActivityPage openActivity(String id) {
        click(accountLink(id));
        return new AccountActivityPage(driver);
    }

    public OpenAccountPage openNewAccount() {
        click(By.linkText("Open New Account"));
        return new OpenAccountPage(driver);
    }

    public BillPayPage openBillPay() {
        click(By.linkText("Bill Pay"));
        return new BillPayPage(driver);
    }

    public TransactionsPage openFindTransactions() {
        click(By.linkText("Find Transactions"));
        return new TransactionsPage(driver);
    }

    public ProfilePage openProfile() {
        click(By.linkText("Update Contact Info"));
        return new ProfilePage(driver);
    }

    public AccountsPage openOverview() {
        click(By.linkText("Accounts Overview"));
        return this;
    }
}
