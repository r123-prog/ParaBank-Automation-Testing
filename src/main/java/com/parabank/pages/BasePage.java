package com.parabank.pages;

import com.parabank.config.TestConfig;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        pauseAfterAction();
    }

    protected void type(By locator, String value) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(value);
        pauseAfterAction();
    }

    protected void selectValue(By locator, String value) {
        new Select(visible(locator)).selectByValue(value);
        pauseAfterAction();
    }

    protected void selectText(By locator, String value) {
        new Select(visible(locator)).selectByVisibleText(value);
        pauseAfterAction();
    }

    private void pauseAfterAction() {
        try {
            TimeUnit.MILLISECONDS.sleep(TestConfig.actionDelayMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Action delay interrupted", e);
        }
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected boolean displayed(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
    }
}
