package com.api.base;

import com.api.constants.TestConstants;
import com.api.utils.AuthManager;
import com.api.utils.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import lombok.extern.log4j.Log4j2;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.*;

@Log4j2
public final class SpecFactory {

    private SpecFactory() {}

    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();

    // --- Request Specifications ---

    public static RequestSpecification holidayOffersSpec() {
        return baseJsonSpec(ConfigManager.getBaseUrl());
    }

    public static RequestSpecification userApiSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getUserApiBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("x-api-key", ConfigManager.getUserApiKey())
                .addFilter(ALLURE_FILTER)
                .log(LogDetail.ALL)
                .build();
    }

    public static RequestSpecification offerApiSpec() {
        return baseJsonSpec(ConfigManager.getOfferApiBaseUrl());
    }

    public static RequestSpecification cartGraphqlSpec() {
        return baseJsonSpec(ConfigManager.getCartGraphqlBaseUrl());
    }

    private static RequestSpecification baseJsonSpec(String baseUri) {
        return new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(ALLURE_FILTER)
                .log(LogDetail.ALL)
                .build();
    }

    // --- Response Specifications ---

    public static ResponseSpecification okJsonResponse() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(TestConstants.MAX_RESPONSE_TIME_LONG), TimeUnit.MILLISECONDS)
                .build();
    }

    public static ResponseSpecification createdJsonResponse() {
        return new ResponseSpecBuilder()
                .expectStatusCode(201)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification noContentResponse() {
        return new ResponseSpecBuilder()
                .expectStatusCode(204)
                .build();
    }

    public static ResponseSpecification responseWithinTime(long maxMillis) {
        return new ResponseSpecBuilder()
                .expectResponseTime(lessThan(maxMillis), TimeUnit.MILLISECONDS)
                .build();
    }

    // --- Auth Header Helpers ---

    public static String bearerToken() {
        return "Bearer " + AuthManager.getAccessToken();
    }
}
