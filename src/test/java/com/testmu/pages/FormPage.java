package com.testmu.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * FormPage: generic form interactions for create/edit forms.
 * Designed for test data-driven validation scenarios.
 */
public class FormPage extends BasePage {

    private static final String SUBMIT_CSS = "[data-testid='form-submit'], button[type='submit'], input[type='submit']";

    @FindBy(css = "[data-testid='form-name'], input[name='name'], #name")
    private WebElement nameField;

    @FindBy(css = "[data-testid='form-email'], input[name='email'], #email")
    private WebElement emailField;

    @FindBy(css = "[data-testid='form-phone'], input[name='phone'], input[type='tel']")
    private WebElement phoneField;

    @FindBy(css = "[data-testid='form-message'], textarea[name='message'], #message, textarea")
    private WebElement messageField;

    @FindBy(css = SUBMIT_CSS)
    private WebElement submitButton;

    @FindBy(css = "[data-testid='form-reset'], button[type='reset']")
    private WebElement resetButton;

    @FindBy(css = ".field-error, .validation-error, [data-testid='field-error']")
    private List<WebElement> fieldErrors;

    @FindBy(css = ".form-success, [data-testid='success-msg'], .alert-success")
    private WebElement successMessage;

    @FindBy(css = ".form-error, [data-testid='form-error'], .alert-danger")
    private WebElement formErrorBanner;

    // ─── Actions ───────────────────────────────────────────────

    @Step("Fill name: {name}")
    public FormPage fillName(String name) {
        if (isDisplayed(nameField)) type(nameField, name);
        return this;
    }

    @Step("Fill email: {email}")
    public FormPage fillEmail(String email) {
        if (isDisplayed(emailField)) type(emailField, email);
        return this;
    }

    @Step("Fill phone: {phone}")
    public FormPage fillPhone(String phone) {
        if (isDisplayed(phoneField)) type(phoneField, phone);
        return this;
    }

    @Step("Fill message")
    public FormPage fillMessage(String message) {
        if (isDisplayed(messageField)) type(messageField, message);
        return this;
    }

    @Step("Submit form")
    public FormPage submit() {
        if (driver.findElements(org.openqa.selenium.By.cssSelector(SUBMIT_CSS)).isEmpty()) {
            return this;
        }

        if (isDisplayed(submitButton)) {
            try {
                click(submitButton);
            } catch (RuntimeException ex) {
                logger.warn("Primary submit click failed, falling back to JS click: {}", ex.getMessage());
                jsClick(submitButton);
            }
        }
        return this;
    }

    @Step("Reset form")
    public FormPage reset() {
        if (isDisplayed(resetButton)) click(resetButton);
        return this;
    }

    // ─── State ─────────────────────────────────────────────────

    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty() && fieldErrors.stream().anyMatch(WebElement::isDisplayed);
    }

    public List<String> getFieldErrorMessages() {
        return fieldErrors.stream()
            .filter(WebElement::isDisplayed)
            .map(WebElement::getText)
            .collect(Collectors.toList());
    }

    public boolean isSuccessMessageDisplayed() {
        return isDisplayed(successMessage);
    }

    public String getSuccessMessageText() {
        return isDisplayed(successMessage) ? getText(successMessage) : "";
    }

    public boolean isFormErrorDisplayed() {
        return isDisplayed(formErrorBanner);
    }

    public boolean isSubmitButtonEnabled() {
        return isEnabled(submitButton);
    }
}
