package com.testmu.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage: encapsulates all login screen interactions.
 * Uses data-testid locators for selector stability.
 */
public class LoginPage extends BasePage {

    // ─── Locators (semantic / data-testid strategy) ───────────
    @FindBy(css = "[data-testid='email-input'], [data-testid='username-input'], input[name='email'], input[name='username'], input[autocomplete='username'], input[autocomplete='email'], input[type='email'], input[type='text']")
    private WebElement emailInput;

    @FindBy(css = "[data-testid='password-input'], input[name='password'], input[autocomplete='current-password'], input[type='password']")
    private WebElement passwordInput;

    @FindBy(css = "[data-testid='login-btn'], button[type='submit'], input[type='submit']")
    private WebElement loginButton;

    @FindBy(css = "[data-testid='error-message'], .error-message, .alert-danger, #error")
    private WebElement errorMessage;

    @FindBy(css = "[data-testid='forgot-password-link'], a[href*='forgot']")
    private WebElement forgotPasswordLink;

    @FindBy(css = "[data-testid='remember-me'], input[type='checkbox'][name='remember']")
    private WebElement rememberMeCheckbox;

    // ─── Page Actions ──────────────────────────────────────────

    public LoginPage open() {
        navigateTo(config.baseUrl() + "/login");
        return this;
    }

    @Step("Enter email: {email}")
    public LoginPage enterEmail(String email) {
        type(emailInput, email);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    @Step("Click login button")
    public DashboardPage clickLogin() {
        click(loginButton);
        return new DashboardPage();
    }

    @Step("Login with email: {email}")
    public DashboardPage loginAs(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        return clickLogin();
    }

    @Step("Attempt login with invalid credentials")
    public LoginPage loginWithInvalidCredentials(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        click(loginButton);
        return this;
    }

    @Step("Click Forgot Password")
    public void clickForgotPassword() {
        click(forgotPasswordLink);
    }

    @Step("Toggle Remember Me")
    public LoginPage toggleRememberMe() {
        if (isDisplayed(rememberMeCheckbox)) {
            click(rememberMeCheckbox);
        }
        return this;
    }

    // ─── Assertions / State ────────────────────────────────────

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isLoginButtonEnabled() {
        return isEnabled(loginButton);
    }

    public boolean isOnLoginPage() {
        return waitUtils.waitForUrlContains("/login") || getCurrentUrl().contains("login");
    }
}
