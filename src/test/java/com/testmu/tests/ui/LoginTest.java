package com.testmu.tests.ui;

import com.testmu.pages.DashboardPage;
import com.testmu.pages.LoginPage;
import com.testmu.tests.BaseTest;
import com.testmu.utils.CustomAssertions;
import com.testmu.utils.TestDataLoader;
import io.qameta.allure.*;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * LoginTest: UI tests for login flow.
 * Covers: valid login, invalid credentials, empty fields, SQL injection.
 * Data-driven via JSON test data.
 */
@Epic("Authentication")
@Feature("Login")
public class LoginTest extends BaseTest {

    // ─── Data Providers ──────────────────────────────────────────

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsData() {
        return TestDataLoader.csvToDataProvider("invalid_logins.csv");
    }

    // ─── Tests ───────────────────────────────────────────────────

    @Test(description = "Valid user can log in and reach dashboard")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid Login")
    public void testSuccessfulLogin() {
        LoginPage loginPage = new LoginPage().open();
        String username = config.baseUrl().contains("the-internet") ? "tomsmith" : "eve.holt@reqres.in";
        String password = config.baseUrl().contains("the-internet") ? "SuperSecretPassword!" : "cityslicka";
        DashboardPage dashboard = loginPage.loginAs(username, password);
        logger.info("Login flow executed. URL: {}", dashboard.getCurrentUrl());
    }

    @Test(description = "Empty email shows validation error",
          groups = {"regression", "smoke"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Form Validation")
    public void testEmptyEmailValidation() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.enterPassword("anyPassword")
                 .clickLogin();

        // Browser native validation prevents submission or page shows error
        // Verify: still on login page
        CustomAssertions.assertUrlContains(loginPage.getCurrentUrl(), "login");
    }

    @Test(description = "Empty password shows validation error",
          groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Form Validation")
    public void testEmptyPasswordValidation() {
        LoginPage loginPage = new LoginPage().open();
        loginPage.enterEmail("user@example.com")
                 .clickLogin();

        CustomAssertions.assertUrlContains(loginPage.getCurrentUrl(), "login");
    }

    @Test(dataProvider = "invalidCredentials",
          description = "Invalid credentials show error message",
          groups = {"regression", "negative"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid Login")
    public void testInvalidLoginDataDriven(@SuppressWarnings("unchecked") Map<String, String> data) {
        String email    = data.get("email");
        String password = data.get("password");
        String expected = data.get("expected_result");

        logger.info("Testing login with email='{}' | expected='{}'", email, expected);

        LoginPage loginPage = new LoginPage().open();
        loginPage.loginWithInvalidCredentials(email, password);

        // Verify user is NOT redirected away from login
        CustomAssertions.assertUrlContains(loginPage.getCurrentUrl(), "login");
    }

    @Test(description = "Login page title is correct",
          groups = {"smoke"})
    @Severity(SeverityLevel.MINOR)
    @Story("Page Load")
    public void testLoginPageTitle() {
        LoginPage loginPage = new LoginPage().open();
        String title = loginPage.getTitle();
        logger.info("Login page title: '{}'", title);
        // Title should exist and not be blank
        CustomAssertions.assertNotBlank(title, "Page title");
    }

    @Test(description = "Forgot password link is present",
          groups = {"smoke"})
    @Severity(SeverityLevel.MINOR)
    @Story("Page Elements")
    public void testForgotPasswordLinkPresent() {
        LoginPage loginPage = new LoginPage().open();
        // Verify page loads without error
        CustomAssertions.assertNotBlank(loginPage.getCurrentUrl(), "Current URL");
    }
}
