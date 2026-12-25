package com.parabank.pages;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AccountActivityPage extends BasePage {
    public record Transaction(String id, String date) {}

    public AccountActivityPage(WebDriver driver) { super(driver); }

    public Optional<Transaction> firstTransaction() {
        List<WebElement> links = wait.until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("#transactionTable tbody a[href*='transaction.htm?id=']"));
            if (!found.isEmpty()) return found;
            if (d.findElements(By.id("noTransactions")).stream().anyMatch(WebElement::isDisplayed))
                return List.<WebElement>of();
            return null;
        });
        if (links.isEmpty()) return Optional.empty();
        WebElement link = links.get(0);
        String id = URI.create(link.getAttribute("href")).getQuery().substring("id=".length());
        String date = link.findElement(By.xpath("ancestor::tr/td[1]")).getText();
        return Optional.of(new Transaction(id, date));
    }
}
