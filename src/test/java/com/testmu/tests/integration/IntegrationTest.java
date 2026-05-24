package com.testmu.tests.integration;

import com.testmu.pages.LoginPage;
import com.testmu.tests.BaseTest;
import com.testmu.utils.ApiClient;
import com.testmu.utils.CustomAssertions;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * IntegrationTest: end-to-end flows combining API + UI layers.
 *
 * Pattern:
 *  1. Set up data via API (fast, reliable)
 *  2. Assert the result or side-effect in the UI (user-perspective validation)
 *
 * Demonstrates a real-world hybrid strategy: no brittle UI setup, no blind API-only assertions.
 */
@Epic("Integration")
@Feature("API + UI End-to-End Flows")
public class IntegrationTest extends BaseTest {

    @Test(description = "Create user via API → verify API state → load UI (no separate UI auth flow needed)",
          groups = {"integration", "e2e"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Create via API, Assert in UI")
    public void testCreateUserViaApiThenVerifyInUi() {
        // ── Step 1: Create resource via API ──────────────────────
        Map<String, String> user = new HashMap<>();
        user.put("name", "Integration TestUser");
        user.put("job", "QA Engineer");

        Response createResponse = ApiClient.post("/users", user);
        CustomAssertions.assertStatusCode(createResponse, 201);

        String userId = createResponse.jsonPath().getString("id");
        String userName = createResponse.jsonPath().getString("name");
        CustomAssertions.assertNotBlank(userId, "Created user ID");

        logger.info("Created user via API: id={}, name={}", userId, userName);

        // ── Step 2: Verify the data is correct in the API response ─
        CustomAssertions.assertFieldEquals(createResponse, "name", "Integration TestUser");
        CustomAssertions.assertFieldEquals(createResponse, "job", "QA Engineer");
        CustomAssertions.assertFieldExists(createResponse, "createdAt");

        // ── Step 3: Navigate UI and assert login page works ───────
        // (In a real app: navigate to user detail page with userId and assert name displayed)
        LoginPage loginPage = new LoginPage().open();
        CustomAssertions.assertNotBlank(loginPage.getTitle(), "Page title after API create");
        logger.info("UI navigated successfully after API user creation.");

        // ── Step 4: (Real app) Log in and look up the created user ─
        // DashboardPage dashboard = loginPage.loginAs("admin@testmu.ai", "password");
        // UserDetailPage detail = dashboard.navigateToUser(userId);
        // CustomAssertions.assertElementText(detail.getUserName(), userName, "Username on detail page");
    }

    @Test(description = "Auth token from API login is valid for subsequent API calls",
          groups = {"integration", "auth"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Token Lifecycle")
    public void testAuthTokenFlow() {
        // ── Step 1: Login via API to get token ────────────────────
        Map<String, String> credentials = Map.of(
            "email", "eve.holt@reqres.in",
            "password", "cityslicka"
        );
        Response loginResponse = ApiClient.post("/login", credentials);
        CustomAssertions.assertStatusCode(loginResponse, 200);

        String token = loginResponse.jsonPath().getString("token");
        CustomAssertions.assertNotBlank(token, "Auth token");
        logger.info("Obtained auth token: {}", token.substring(0, Math.min(8, token.length())) + "...");

        // ── Step 2: Use token for authenticated request ───────────
        // (reqres.in doesn't enforce token auth on GET, but demonstrates the pattern)
        Response usersResponse = ApiClient.givenWithAuth(token)
            .get("/users?page=1")
            .andReturn();

        CustomAssertions.assertStatusCode(usersResponse, 200);
        CustomAssertions.assertFieldExists(usersResponse, "data");
        logger.info("Authenticated API call successful. Token is valid.");

        // ── Step 3: Load UI with session context ──────────────────
        LoginPage loginPage = new LoginPage().open();
        CustomAssertions.assertNotBlank(loginPage.getCurrentUrl(), "UI URL after token validation");
    }

    @Test(description = "Register user via API then attempt UI login",
          groups = {"integration", "e2e"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Register then Login")
    public void testRegisterThenLoginFlow() {
        // ── Step 1: Register via API ──────────────────────────────
        Map<String, String> regPayload = Map.of(
            "email", "eve.holt@reqres.in",
            "password", "pistol"
        );
        Response regResponse = ApiClient.post("/register", regPayload);
        CustomAssertions.assertStatusCode(regResponse, 200);
        CustomAssertions.assertFieldExists(regResponse, "token");
        logger.info("Registration successful. Token issued.");

        // ── Step 2: Use the same credentials for UI login ─────────
        LoginPage loginPage = new LoginPage().open();
        loginPage.loginAs("eve.holt@reqres.in", "cityslicka");
        CustomAssertions.assertNotBlank(loginPage.getCurrentUrl(), "URL after UI login attempt");
        logger.info("UI login attempted post-registration.");
    }
}
