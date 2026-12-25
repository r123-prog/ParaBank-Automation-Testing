package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegistrationPage extends BasePage {
    public record Customer(String firstName, String lastName, String street, String city,
                           String state, String zip, String phone, String ssn,
                           String username, String password) {
    }

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    private By field(String name) {
        return By.name("customer." + name);
    }

    public boolean isFormVisible() {
        return displayed(field("firstName"));
    }

    public void submit(Customer customer, String confirmation) {
        type(field("firstName"), customer.firstName());
        type(field("lastName"), customer.lastName());
        type(field("address.street"), customer.street());
        type(field("address.city"), customer.city());
        type(field("address.state"), customer.state());
        type(field("address.zipCode"), customer.zip());
        type(field("phoneNumber"), customer.phone());
        type(field("ssn"), customer.ssn());
        type(field("username"), customer.username());
        type(field("password"), customer.password());
        type(By.name("repeatedPassword"), confirmation);
        click(By.cssSelector("#customerForm input[type='submit']"));
    }

    public String passwordError() {
        return text(By.cssSelector("#customer\\.passwordError, #customerForm .error"));
    }

    public String successHeading() {
        return text(By.id("rightPanel"));
    }

    public String validationError() {
        return text(By.cssSelector("#customerForm .error"));
    }
}
