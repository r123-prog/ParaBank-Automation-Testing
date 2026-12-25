package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProfilePage extends BasePage {
    private final By phone = By.name("customer.phoneNumber");

    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    public String phone() {
        return wait.until(d -> {
            String value = d.findElement(phone).getAttribute("value");
            return value == null || value.isBlank() ? null : value;
        });
    }

    public void updatePhone(String value) {
        type(phone, value);
        click(By.cssSelector("input[value='Update Profile']"));
        text(By.cssSelector("#updateProfileResult h1"));
    }

    public String confirmation() {
        return text(By.id("updateProfileResult"));
    }

    public ProfilePage reopen() {
        click(By.linkText("Update Contact Info"));
        return this;
    }
}
