package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LookupPage extends BasePage {
    public LookupPage(WebDriver driver) {
        super(driver);
    }

    public boolean isFormVisible() {
        return displayed(By.name("firstName")) && displayed(By.name("ssn"));
    }
}
