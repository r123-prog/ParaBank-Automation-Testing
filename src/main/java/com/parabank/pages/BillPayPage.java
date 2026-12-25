package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class BillPayPage extends BasePage {
    public record Payee(String name, String street, String city, String state, String zip, String phone,
                        String account) {
    }

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    private By field(String name) {
        return By.name(name);
    }

    public void submit(Payee payee, String amount, String from) {
        type(field("payee.name"), payee.name());
        type(field("payee.address.street"), payee.street());
        type(field("payee.address.city"), payee.city());
        type(field("payee.address.state"), payee.state());
        type(field("payee.address.zipCode"), payee.zip());
        type(field("payee.phoneNumber"), payee.phone());
        type(field("payee.accountNumber"), payee.account());
        type(field("verifyAccount"), payee.account());
        type(field("amount"), amount);
        selectValue(field("fromAccountId"), from);
        send();
    }

    public void send() {
        click(By.cssSelector("input[value='Send Payment']"));
    }

    public String confirmation() {
        return text(By.id("billpayResult"));
    }

    public String requiredNameError() {
        return text(By.id("validationModel-name"));
    }

    public String validationMessage() {
        return wait.until(d -> {
            String message = d.findElements(By.cssSelector("[id^='validationModel-'], #billpayForm .error"))
                    .stream().filter(e -> e.isDisplayed()).map(e -> e.getText().trim())
                    .filter(s -> !s.isBlank()).findFirst().orElse("");
            if (!message.isBlank()) return message;
            message = (String) ((JavascriptExecutor) d).executeScript(
                    "const e = Array.from(document.querySelectorAll('input')).find(x => x.willValidate && !x.validity.valid); return e ? e.validationMessage : '';");
            if (!message.isBlank()) return message;
            if (d.findElements(By.id("billpayResult")).stream().anyMatch(e -> e.isDisplayed())) return "";
            return null;
        });
    }
}
