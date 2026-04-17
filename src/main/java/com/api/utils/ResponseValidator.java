package com.api.utils;

import com.api.exceptions.ApiStatusCodeException;
import io.qameta.allure.Step;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;

@Log4j2
public final class ResponseValidator {

    private ResponseValidator() {}

    public static ValidatableResponse expectBody(Response response) {
        return response.then();
    }

    @Step("Validate status code: expected={expectedCode}")
    public static void validateStatusCode(Response response, int expectedCode) {
        int actualStatusCode = response.getStatusCode();
        log.info("Validating status code: expected={}, actual={}", expectedCode, actualStatusCode);
        throwOnMismatch(actualStatusCode == expectedCode, expectedCode, actualStatusCode);
    }

    @Step("Validate status code is one of expected codes")
    public static void validateStatusCodeIn(Response response, int... expectedCodes) {
        int actualStatusCode = response.getStatusCode();
        boolean matches = IntStream.of(expectedCodes).anyMatch(code -> code == actualStatusCode);
        log.info("Validating status code {} is in {}", actualStatusCode, Arrays.toString(expectedCodes));
        throwOnMismatch(matches, expectedCodes[0], actualStatusCode);
    }

    @Step("Validate field [{jsonPath}] equals {expectedValue}")
    public static void validateJsonField(Response response, String jsonPath, Object expectedValue) {
        log.info("Validating field [{}] equals {}", jsonPath, expectedValue);
        response.then().body(jsonPath, equalTo(expectedValue));
    }

    @Step("Validate field [{jsonPath}] is not null")
    public static void validateNotNull(Response response, String jsonPath) {
        log.info("Validating field [{}] is present", jsonPath);
        response.then().body(jsonPath, notNullValue());
    }

    @Step("Validate multiple fields are not null")
    public static void validateAllNotNull(Response response, String... jsonPaths) {
        Stream.of(jsonPaths).forEach(path -> validateNotNull(response, path));
    }

    @Step("Validate field [{jsonPath}] is null")
    public static void validateIsNull(Response response, String jsonPath) {
        log.info("Validating field [{}] is null", jsonPath);
        response.then().body(jsonPath, nullValue());
    }

    @Step("Validate list [{jsonPath}] is not empty")
    public static void validateListNotEmpty(Response response, String jsonPath) {
        log.info("Validating list [{}] is not empty", jsonPath);
        response.then().body(jsonPath, is(not(empty())));
    }

    @Step("Validate list [{jsonPath}] size >= {minSize}")
    public static void validateListMinSize(Response response, String jsonPath, int minSize) {
        log.info("Validating list [{}] size >= {}", jsonPath, minSize);
        response.then().body(jsonPath, hasSize(greaterThanOrEqualTo(minSize)));
    }

    @Step("Validate field [{jsonPath}] matches regex pattern")
    public static void validateStringMatches(Response response, String jsonPath, String regex) {
        log.info("Validating field [{}] matches regex", jsonPath);
        response.then().body(jsonPath, matchesPattern(regex));
    }

    @Step("Validate field [{jsonPath}] is not blank")
    public static void validateStringNotBlank(Response response, String jsonPath) {
        String actual = response.jsonPath().getString(jsonPath);
        log.info("Validating field [{}] is not blank", jsonPath);
        Assert.assertTrue(StringUtils.isNotBlank(actual), "Field is null/blank at: " + jsonPath);
    }

    @Step("Validate field [{jsonPath}] > {minValue}")
    public static void validateGreaterThan(Response response, String jsonPath, double minValue) {
        log.info("Validating field [{}] > {}", jsonPath, minValue);
        response.then().body(jsonPath, greaterThan((float) minValue));
    }

    @Step("Validate Content-Type contains '{expectedType}'")
    public static void validateContentType(Response response, String expectedType) {
        log.info("Validating Content-Type contains '{}'", expectedType);
        response.then().contentType(expectedType);
    }

    @Step("Validate response against JSON schema: {schemaFileName}")
    public static void validateJsonSchema(Response response, String schemaFileName) {
        log.info("Validating response against schema: {}", schemaFileName);
        response.then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFileName));
    }

    @Step("Validate response time <= {maxMillis}ms")
    public static void validateResponseTime(Response response, long maxMillis) {
        long actual = response.getTime();
        log.info("Response time: {}ms (max allowed: {}ms)", actual, maxMillis);
        Assert.assertTrue(actual <= maxMillis, "Response time exceeded: " + actual + "ms");
    }

    public static void logResponseBody(Response response) {
        log.info("Response Body:\n{}", response.getBody().asPrettyString());
    }

    @Step("Validate response body is empty")
    public static void validateResponseBodyEmpty(Response response) {
        String body = response.getBody().asString();
        log.info("Validating response body is empty");
        Assert.assertTrue(StringUtils.isBlank(body), "Response body should be empty, got: " + body);
    }

    @Step("Validate no GraphQL errors present")
    public static void validateNoGraphQLErrors(Response response) {
        log.info("Validating no GraphQL errors present");
        response.then().body("errors", nullValue());
    }

    @Step("Validate GraphQL errors are present")
    public static void validateGraphQLErrorsPresent(Response response) {
        log.info("Validating GraphQL errors are present");
        response.then().body("errors", notNullValue());
    }

    @Step("Validate field [{jsonPath}] contains '{substring}'")
    public static void validateFieldContains(Response response, String jsonPath, String substring) {
        log.info("Validating field [{}] contains '{}'", jsonPath, substring);
        response.then().body(jsonPath, containsString(substring));
    }

    @Step("Validate list [{jsonPath}] contains item")
    public static void validateListContainsItem(Response response, String jsonPath, Object item) {
        log.info("Validating list [{}] contains {}", jsonPath, item);
        response.then().body(jsonPath, hasItem(item));
    }

    @Step("Validate list [{jsonPath}] contains all items")
    public static void validateListContainsAll(Response response, String jsonPath, Object... items) {
        log.info("Validating list [{}] contains all of {}", jsonPath, Arrays.toString(items));
        response.then().body(jsonPath, hasItems(items));
    }

    private static void throwOnMismatch(boolean condition, int expectedCode, int actualStatusCode) {
        try {
            Assert.assertTrue(condition,
                    String.format("API status code mismatch: expected=%d, actual=%d", expectedCode, actualStatusCode));
        } catch (AssertionError e) {
            throw new ApiStatusCodeException(expectedCode, actualStatusCode);
        }
    }
}
