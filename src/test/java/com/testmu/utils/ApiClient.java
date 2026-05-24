package com.testmu.utils;

import com.testmu.config.ConfigManager;
import com.testmu.config.FrameworkConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * ApiClient: base REST Assured wrapper.
 * Centralises base URI, auth, logging, and Allure attachment.
 */
public class ApiClient {

    private static final Logger logger = LogManager.getLogger(ApiClient.class);
    private static final FrameworkConfig config = ConfigManager.getConfig();
    private static RequestSpecification baseSpec;

    static {
        RestAssured.baseURI = config.apiBaseUrl();
        RequestSpecBuilder requestSpecBuilder = new RequestSpecBuilder()
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .log(LogDetail.ALL);

        if (config.apiKey() != null && !config.apiKey().isBlank()) {
            requestSpecBuilder.addHeader("x-api-key", config.apiKey());
        }

        baseSpec = requestSpecBuilder.build();
        logger.info("ApiClient initialized. Base URI: {}", config.apiBaseUrl());
    }

    // ─── Factory Methods ─────────────────────────────────────────

    public static RequestSpecification given() {
        return RestAssured.given().spec(baseSpec);
    }

    public static RequestSpecification givenWithAuth(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    public static RequestSpecification givenWithApiKey(String key) {
        return given().header("x-api-key", key);
    }

    // ─── CRUD Helpers ────────────────────────────────────────────

    public static Response get(String endpoint) {
        logger.info("GET {}", endpoint);
        return given().get(endpoint);
    }

    public static Response get(String endpoint, Map<String, ?> queryParams) {
        logger.info("GET {} | params: {}", endpoint, queryParams);
        return given().queryParams(queryParams).get(endpoint);
    }

    public static Response post(String endpoint, Object body) {
        logger.info("POST {} | body: {}", endpoint, body);
        return given().body(body).post(endpoint);
    }

    public static Response put(String endpoint, Object body) {
        logger.info("PUT {}", endpoint);
        return given().body(body).put(endpoint);
    }

    public static Response patch(String endpoint, Object body) {
        logger.info("PATCH {}", endpoint);
        return given().body(body).patch(endpoint);
    }

    public static Response delete(String endpoint) {
        logger.info("DELETE {}", endpoint);
        return given().delete(endpoint);
    }

    // ─── Authenticated CRUD ──────────────────────────────────────

    public static Response authPost(String endpoint, Object body, String token) {
        return givenWithAuth(token).body(body).post(endpoint);
    }

    public static Response authGet(String endpoint, String token) {
        return givenWithAuth(token).get(endpoint);
    }

    // ─── Assertion Helpers ───────────────────────────────────────

    public static void assertStatusCode(Response response, int expectedStatus) {
        int actual = response.getStatusCode();
        if (actual != expectedStatus) {
            throw new AssertionError(
                String.format("Expected status %d but got %d. Body: %s",
                    expectedStatus, actual, response.getBody().asString())
            );
        }
    }

    public static void assertResponseTime(Response response, long maxMs) {
        long time = response.getTime();
        if (time > maxMs) {
            throw new AssertionError(
                String.format("Response time %dms exceeded limit of %dms", time, maxMs)
            );
        }
    }
}
