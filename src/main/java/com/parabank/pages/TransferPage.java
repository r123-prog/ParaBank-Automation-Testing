package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class TransferPage extends BasePage {
    public TransferPage(WebDriver driver) { super(driver); }

    public void transfer(String amount, String from, String to) {
        type(By.id("amount"), amount);
        new Select(visible(By.id("fromAccountId"))).selectByVisibleText(from);
        new Select(visible(By.id("toAccountId"))).selectByVisibleText(to);
        click(By.cssSelector("input[value='Transfer']"));
    }

    public String confirmation() { return text(By.cssSelector("#showResult h1")); }

    public boolean completed() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("showResult")),
                ExpectedConditions.visibilityOfElementLocated(By.id("showError")),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#showForm p.error:not([style*='display: none'])"))));
        return driver.findElement(By.id("showResult")).isDisplayed();
    }

    public String rejectionMessage() {
        return wait.until(d -> d.findElements(By.cssSelector("#showError .error, #showForm p.error"))
                .stream().filter(e -> e.isDisplayed()).map(e -> e.getText().trim())
                .filter(s -> !s.isBlank()).findFirst().orElse(null));
    }
}
