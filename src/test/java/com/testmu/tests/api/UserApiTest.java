package com.testmu.tests.api;

import com.testmu.utils.ApiClient;
import com.testmu.utils.CustomAssertions;
import com.testmu.utils.TestDataLoader;
import io.qameta.allure.*;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * UserApiTest: CRUD operations against reqres.in (public test API).
 * Covers: GET, POST, PUT, PATCH, DELETE, schema validation, error handling.
 */
@Epic("API")
@Feature("User API")
public class UserApiTest {

    private static final Logger logger = LogManager.getLogger(UserApiTest.class);
    private static final long RESPONSE_TIME_THRESHOLD_MS = 3000;

    @DataProvider(name = "userPages")
    public Object[][] userPages() {
        return new Object[][]{{1}, {2}};
    }

    // ─── GET ─────────────────────────────────────────────────────

    @Test(dataProvider = "userPages",
          description = "GET /users returns 200 with paginated data",
          groups = {"api", "smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("List Users")
    public void testGetUsers(int page) {
        logger.info("Fetching user list page {}", page);
        Response response = ApiClient.get("/users", Map.of("page", page));

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertResponseTimeBelow(response, RESPONSE_TIME_THRESHOLD_MS);
        CustomAssertions.assertFieldExists(response, "data");
        CustomAssertions.assertFieldExists(response, "total");
        CustomAssertions.assertFieldExists(response, "page");

        int returnedPage = response.jsonPath().getInt("page");
        CustomAssertions.assertFieldEquals(response, "page", page);
        logger.info("Page {} returned {} users", page, returnedPage);
    }

    @Test(description = "GET /users/:id returns single user",
          groups = {"api", "smoke"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Get User")
    public void testGetSingleUser() {
        Response response = ApiClient.get("/users/2");

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertFieldExists(response, "data.id");
        CustomAssertions.assertFieldExists(response, "data.email");
        CustomAssertions.assertFieldEquals(response, "data.id", 2);
        CustomAssertions.assertResponseTimeBelow(response, RESPONSE_TIME_THRESHOLD_MS);
    }

    @Test(description = "GET /users/:id for non-existent user returns 404",
          groups = {"api", "regression", "negative"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Error Handling - 404")
    public void testGetNonExistentUser() {
        Response response = ApiClient.get("/users/9999");
        CustomAssertions.assertStatusCode(response, 404);
    }

    // ─── POST ────────────────────────────────────────────────────

    @Test(description = "POST /users creates a new user and returns 201",
          groups = {"api", "smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Create User")
    public void testCreateUser() {
        Map<String, String> body = new HashMap<>();
        body.put("name", "Jane Smith");
        body.put("job", "SDET");

        Response response = ApiClient.post("/users", body);

        CustomAssertions.assertStatusCode(response, 201);
        CustomAssertions.assertFieldExists(response, "id");
        CustomAssertions.assertFieldExists(response, "createdAt");
        CustomAssertions.assertFieldEquals(response, "name", "Jane Smith");
        CustomAssertions.assertFieldEquals(response, "job", "SDET");
        CustomAssertions.assertResponseTimeBelow(response, RESPONSE_TIME_THRESHOLD_MS);

        logger.info("Created user with id={}", response.jsonPath().getString("id"));
    }

    @Test(description = "POST /register with valid data returns token",
          groups = {"api", "regression", "auth"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Authentication")
    public void testRegisterSuccess() {
        Map<String, String> body = Map.of(
            "email", "eve.holt@reqres.in",
            "password", "pistol"
        );
        Response response = ApiClient.post("/register", body);

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertFieldExists(response, "token");
        CustomAssertions.assertFieldExists(response, "id");
    }

    @Test(description = "POST /register without password returns 400",
          groups = {"api", "negative", "auth"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Error Handling - 400")
    public void testRegisterMissingPassword() {
        Map<String, String> body = Map.of("email", "test@example.com");
        Response response = ApiClient.post("/register", body);

        CustomAssertions.assertStatusCode(response, 400);
        CustomAssertions.assertFieldExists(response, "error");
    }

    @Test(description = "POST /login with valid credentials returns token",
          groups = {"api", "smoke", "auth"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Authentication")
    public void testLoginSuccess() {
        Map<String, String> body = Map.of(
            "email", "eve.holt@reqres.in",
            "password", "cityslicka"
        );
        Response response = ApiClient.post("/login", body);

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertFieldExists(response, "token");

        String token = response.jsonPath().getString("token");
        CustomAssertions.assertNotBlank(token, "Auth token");
    }

    @Test(description = "POST /login with invalid credentials returns 400",
          groups = {"api", "negative", "auth"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Authentication - Negative")
    public void testLoginFailure() {
        Map<String, String> body = Map.of(
            "email", "unknown@example.com",
            "password", "wrongpassword"
        );
        Response response = ApiClient.post("/login", body);

        CustomAssertions.assertStatusCode(response, 400);
        CustomAssertions.assertFieldExists(response, "error");
    }

    // ─── PUT ─────────────────────────────────────────────────────

    @Test(description = "PUT /users/:id fully updates a user",
          groups = {"api", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Update User")
    public void testUpdateUserPut() {
        Map<String, String> body = Map.of("name", "John Updated", "job", "Senior SDET");
        Response response = ApiClient.put("/users/2", body);

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertFieldEquals(response, "name", "John Updated");
        CustomAssertions.assertFieldEquals(response, "job", "Senior SDET");
        CustomAssertions.assertFieldExists(response, "updatedAt");
    }

    // ─── PATCH ───────────────────────────────────────────────────

    @Test(description = "PATCH /users/:id partially updates a user",
          groups = {"api", "regression"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Update User")
    public void testUpdateUserPatch() {
        Map<String, String> body = Map.of("job", "Lead QA");
        Response response = ApiClient.patch("/users/2", body);

        CustomAssertions.assertStatusCode(response, 200);
        CustomAssertions.assertFieldEquals(response, "job", "Lead QA");
        CustomAssertions.assertFieldExists(response, "updatedAt");
    }

    // ─── DELETE ──────────────────────────────────────────────────

    @Test(description = "DELETE /users/:id returns 204",
          groups = {"api", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Delete User")
    public void testDeleteUser() {
        Response response = ApiClient.delete("/users/2");
        CustomAssertions.assertStatusCode(response, 204);
    }

    // ─── Schema Validation ───────────────────────────────────────

    @Test(description = "GET /users response matches JSON schema",
          groups = {"api", "regression", "schema"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Schema Validation")
    public void testUserListSchemaValidation() {
        Response response = ApiClient.get("/users", Map.of("page", 1));
        CustomAssertions.assertStatusCode(response, 200);

        // Schema validated against file in resources
        response.then().assertThat()
            .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("testdata/schemas/user_list_schema.json"));
    }

    // ─── Response Time ───────────────────────────────────────────

    @Test(description = "All key endpoints respond within SLA",
          groups = {"api", "performance"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Performance")
    public void testResponseTimeSla() {
        String[] endpoints = {"/users?page=1", "/users/1"};
        for (String ep : endpoints) {
            Response r = ApiClient.get(ep);
            CustomAssertions.assertResponseTimeBelow(r, RESPONSE_TIME_THRESHOLD_MS);
            logger.info("Endpoint '{}' responded in {}ms", ep, r.getTime());
        }
    }
}
