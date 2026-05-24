package com.testmu.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.testng.Assert.*;

/**
 * CustomAssertions: domain-specific, descriptive assertion helpers.
 * Wraps TestNG/RestAssured assertions with meaningful error messages.
 */
public class CustomAssertions {

    private static final Logger logger = LogManager.getLogger(CustomAssertions.class);

    private CustomAssertions() {}

    // ─── API Assertions ──────────────────────────────────────────

    public static void assertStatusCode(Response response, int expected) {
        int actual = response.getStatusCode();
        logger.info("Asserting status code: expected={}, actual={}", expected, actual);
        assertEquals(actual, expected,
            String.format("Expected HTTP %d but got %d. Response: %s",
                expected, actual, response.getBody().asString()));
    }

    public static void assertStatusCodeIn(Response response, int... allowedCodes) {
        int actual = response.getStatusCode();
        for (int code : allowedCodes) {
            if (actual == code) return;
        }
        fail(String.format("Status %d not in allowed set. Body: %s",
            actual, response.getBody().asString()));
    }

    public static void assertFieldExists(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        assertNotNull(value, "Expected JSON field '" + jsonPath + "' to exist but it was null.");
    }

    public static void assertFieldEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        assertEquals(actual, expected,
            String.format("Field '%s': expected='%s', actual='%s'", jsonPath, expected, actual));
    }

    public static void assertResponseTimeBelow(Response response, long thresholdMs) {
        long actualMs = response.getTime();
        logger.info("Response time: {}ms (limit: {}ms)", actualMs, thresholdMs);
        assertTrue(actualMs <= thresholdMs,
            String.format("Response time %dms exceeded threshold of %dms", actualMs, thresholdMs));
    }

    public static void assertBodyContains(Response response, String text) {
        String body = response.getBody().asString();
        assertTrue(body.contains(text),
            String.format("Expected body to contain '%s'. Actual body: %s", text, body));
    }

    public static void assertBodyNotEmpty(Response response) {
        String body = response.getBody().asString();
        assertNotNull(body);
        assertFalse(body.isEmpty(), "Response body should not be empty.");
    }

    public static void assertContentType(Response response, String expectedContentType) {
        String actual = response.getContentType();
        assertTrue(actual.contains(expectedContentType),
            String.format("Expected content-type '%s' but got '%s'", expectedContentType, actual));
    }

    // ─── UI Assertions ───────────────────────────────────────────

    public static void assertPageTitle(String actual, String expected) {
        logger.info("Asserting page title: expected='{}', actual='{}'", expected, actual);
        assertEquals(actual, expected,
            String.format("Page title mismatch. Expected: '%s', Got: '%s'", expected, actual));
    }

    public static void assertUrlContains(String currentUrl, String expectedFragment) {
        logger.info("Asserting URL contains: '{}'", expectedFragment);
        assertTrue(currentUrl.contains(expectedFragment),
            String.format("URL '%s' does not contain '%s'", currentUrl, expectedFragment));
    }

    public static void assertElementVisible(boolean isVisible, String elementDescription) {
        assertTrue(isVisible,
            String.format("Expected element to be visible: %s", elementDescription));
    }

    public static void assertElementText(String actual, String expected, String context) {
        assertEquals(actual.trim(), expected.trim(),
            String.format("[%s] Text mismatch. Expected: '%s', Got: '%s'", context, expected, actual));
    }

    // ─── Generic ─────────────────────────────────────────────────

    public static void assertNotBlank(String value, String fieldName) {
        assertNotNull(value, fieldName + " should not be null");
        assertFalse(value.isBlank(), fieldName + " should not be blank");
    }

    public static void assertPositiveNumber(Number value, String fieldName) {
        assertNotNull(value, fieldName + " should not be null");
        assertTrue(value.doubleValue() > 0,
            String.format("%s should be positive, got: %s", fieldName, value));
    }
}
