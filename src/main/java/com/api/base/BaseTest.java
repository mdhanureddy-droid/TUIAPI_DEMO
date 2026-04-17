package com.api.base;

import com.api.constants.TestConstants;
import com.api.utils.ConfigManager;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import lombok.extern.log4j.Log4j2;
import org.testng.annotations.BeforeClass;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

@Log4j2
public class BaseTest {

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeClass(alwaysRun = true)
    @Step("Initialize API Test Framework")
    public void setup() {
        log.info("=== Initializing API Test Framework ===");

        requestSpec = SpecFactory.holidayOffersSpec();

        responseSpec = new ResponseSpecBuilder()
                .expectResponseTime(
                        lessThan(TestConstants.MAX_RESPONSE_TIME_LONG),
                        TimeUnit.MILLISECONDS)
                .build();

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        log.info("Base URL: {}", ConfigManager.getBaseUrl());
    }
}
