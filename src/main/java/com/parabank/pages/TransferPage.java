package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class TransferPage extends BasePage {
    public TransferPage(WebDriver driver) {
        super(driver);
    }

    public void transfer(String amount, String from, String to) {
        type(By.id("amount"), amount);
        selectText(By.id("fromAccountId"), from);
        selectText(By.id("toAccountId"), to);
        click(By.cssSelector("input[value='Transfer']"));
    }

    public String confirmation() {
        return text(By.cssSelector("#showResult h1"));
    }

    public boolean completed() {
        String result = wait.until(d -> {
            if (d.findElements(By.id("showResult")).stream().anyMatch(e -> e.isDisplayed())) return "completed";
            if (!visibleRejection().isBlank()) return "rejected";
            return null;
        });
        return result.equals("completed");
    }

    public String rejectionMessage() {
        return wait.until(d -> {
            String message = visibleRejection();
            return message.isBlank() ? null : message;
        });
    }

    private String visibleRejection() {
        String message = driver.findElements(By.cssSelector("#showError, #showForm p.error")).stream()
                .filter(e -> e.isDisplayed()).map(e -> e.getText().trim())
                .filter(s -> !s.isBlank()).findFirst().orElse("");
        if (!message.isBlank()) return message;
        return (String) ((JavascriptExecutor) driver).executeScript(
                "const e = document.querySelector('#amount'); return e && !e.validity.valid ? e.validationMessage : '';");
    }
}
