package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class OpenAccountPage extends BasePage {
    public OpenAccountPage(WebDriver driver) { super(driver); }

    public String open(String type, String fundingAccount) {
        new Select(visible(By.id("type"))).selectByVisibleText(type);
        new Select(visible(By.id("fromAccountId"))).selectByValue(fundingAccount);
        click(By.cssSelector("#openAccountForm input[type='button']"));
        return text(By.id("newAccountId"));
    }

    public String confirmation() { return text(By.id("openAccountResult")); }
}
