package com.parabank.pages;

import com.parabank.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class LoginPage extends BasePage {
    private final By username = By.cssSelector("#loginPanel input[name='username']");
    private final By password = By.cssSelector("#loginPanel input[name='password']");
    private final By login = By.cssSelector("#loginPanel input[type='submit']");
    private final By register = By.linkText("Register");
    private final By forgot = By.linkText("Forgot login info?");
    private final By error = By.cssSelector("#rightPanel .error");

    public LoginPage(WebDriver driver) { super(driver); }

    public LoginPage open() {
        driver.get(TestConfig.baseUrl());
        visible(username);
        return this;
    }

    public void login(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(login);
    }

    public AccountsPage loginAndOpenAccounts(String user, String pass) {
        login(user, pass);
        wait.withMessage("No login result appeared. Check the ParaBank page and server.");
        wait.until(d -> {
            List<WebElement> errors = d.findElements(error);
            for (WebElement element : errors) {
                if (element.isDisplayed() && !element.getText().isBlank()) {
                    throw new IllegalStateException("ParaBank login failed: " + element.getText().trim());
                }
            }
            return d.findElements(By.linkText("Accounts Overview")).stream().anyMatch(WebElement::isDisplayed);
        });
        click(By.linkText("Accounts Overview"));
        AccountsPage accounts = new AccountsPage(driver);
        accounts.isOverviewVisible();
        return accounts;
    }

    public String errorMessage() { return text(error); }

    public RegistrationPage openRegistration() {
        click(register);
        return new RegistrationPage(driver);
    }

    public LookupPage openLookup() {
        click(forgot);
        return new LookupPage(driver);
    }

    public boolean isLoginVisible() { return displayed(username); }
}
