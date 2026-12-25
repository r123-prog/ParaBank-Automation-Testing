package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OpenAccountPage extends BasePage {
    public OpenAccountPage(WebDriver driver) {
        super(driver);
    }

    public String open(String type, String fundingAccount) {
        selectText(By.id("type"), type);
        selectValue(By.id("fromAccountId"), fundingAccount);
        click(By.cssSelector("#openAccountForm input[type='button']"));
        return text(By.id("newAccountId"));
    }

    public String confirmation() {
        return text(By.id("openAccountResult"));
    }
}
