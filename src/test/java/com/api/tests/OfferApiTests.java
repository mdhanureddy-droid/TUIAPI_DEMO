package com.api.tests;

import com.api.annotations.Order;
import com.api.annotations.RetryOnStatusCode;
import com.api.base.RestClient;
import com.api.base.SpecFactory;
import com.api.constants.HttpStatus;
import com.api.constants.TestConstants;
import com.api.endpoints.Endpoints;
import com.api.listeners.TestLifecycleListener;
import com.api.listeners.TestOrderListener;
import com.api.listeners.RetryTransformer;
import com.api.models.offer.OfferRequest;
import com.api.testdata.OfferDataBuilder;
import com.api.utils.JsonUtils;
import com.api.utils.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;
import org.testng.annotations.*;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@Log4j2
@Epic("Offer API")
@Feature("V5 Offer - Package Pricing")
@Listeners({TestOrderListener.class, TestLifecycleListener.class, RetryTransformer.class})
public class OfferApiTests {

    private static final String JSON_PATH_CART_ID = "cartId";
    private static final String JSON_PATH_MESSAGES = "messages";
    private static final String HEADER_CORRELATION_ID = "c55325a1-508c-4bd8-9483-38269602e4f2";
    private static final String HEADER_ENVIRONMENT = "ST3";

    private RestClient client;
    private Map<String, String> headers;

    @BeforeClass(alwaysRun = true)
    public void init() {
        client = new RestClient(SpecFactory.offerApiSpec());
        headers = Map.of(
                "x-correlation-id", HEADER_CORRELATION_ID,
                "X-Environment", HEADER_ENVIRONMENT,
                "Authorization", SpecFactory.bearerToken()
        );
        log.info("Offer API initialized");
    }

    @Test
    @Order(1)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 3000)
    @Story("Create Offer")
    @Description("Verify POST /v5/offer returns 200 with valid cartId and empty messages")
    @Severity(SeverityLevel.BLOCKER)
    public void testCreateOfferFromTestData() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);
        Response response = client.postWithHeaders(Endpoints.OFFER, request, headers);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body(JSON_PATH_CART_ID, matchesPattern(TestConstants.UUID_REGEX))
                .body(JSON_PATH_MESSAGES, notNullValue());

        log.info("Created offer with cartId: {}", response.jsonPath().getString(JSON_PATH_CART_ID));
    }

    @Test
    @Order(2)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 3000)
    @Story("Create Offer")
    @Description("Verify POST /v5/offer returns 200 with cartId using builder")
    @Severity(SeverityLevel.BLOCKER)
    public void testCreateOfferWithBuilder() {
        OfferRequest request = OfferDataBuilder.defaultOfferRequest();
        Response response = client.postWithHeaders(Endpoints.OFFER, request, headers);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body(JSON_PATH_CART_ID, notNullValue())
                .body(JSON_PATH_MESSAGES, notNullValue())
                .body("$", hasKey(JSON_PATH_CART_ID))
                .body("$", hasKey(JSON_PATH_MESSAGES));
    }

    @Test
    @Order(3)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 3000)
    @Story("Create Offer - CartId Uniqueness")
    @Description("Verify two consecutive offer calls return different cartIds")
    @Severity(SeverityLevel.CRITICAL)
    public void testOfferCartIdUniqueness() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);

        Response firstResponse = client.postWithHeaders(Endpoints.OFFER, request, headers);
        Response secondResponse = client.postWithHeaders(Endpoints.OFFER, request, headers);

        ResponseValidator.validateStatusCode(firstResponse, HttpStatus.OK);
        ResponseValidator.validateStatusCode(secondResponse, HttpStatus.OK);

        String firstCartId = firstResponse.jsonPath().getString(JSON_PATH_CART_ID);
        String secondCartId = secondResponse.jsonPath().getString(JSON_PATH_CART_ID);

        Assert.assertTrue(StringUtils.isNotBlank(firstCartId), "First cartId should not be blank");
        Assert.assertTrue(StringUtils.isNotBlank(secondCartId), "Second cartId should not be blank");
        Assert.assertNotEquals(firstCartId, secondCartId, "Two offer calls should produce different cartIds");
    }

    @Test
    @Order(4)
    @RetryOnStatusCode
    @Story("Create Offer - Validate Messages")
    @Description("Verify offer response contains empty messages array for valid request")
    @Severity(SeverityLevel.NORMAL)
    public void testOfferMessagesEmpty() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);
        Response response = client.postWithHeaders(Endpoints.OFFER, request, headers);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body(JSON_PATH_MESSAGES, notNullValue())
                .body(JSON_PATH_MESSAGES, empty());
    }

    @Test
    @Order(5)
    @Story("Create Offer - Empty Body")
    @Description("Verify POST /v5/offer with empty body returns 400/422/500")
    @Severity(SeverityLevel.NORMAL)
    public void testOfferEmptyBody() {
        Response response = client.postWithHeaders(Endpoints.OFFER, "{}", headers);

        ResponseValidator.validateStatusCodeIn(response,
                HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    @Order(6)
    @Story("Create Offer - Missing Environment Header")
    @Description("Verify POST /v5/offer without X-Environment header")
    @Severity(SeverityLevel.NORMAL)
    public void testOfferMissingEnvironmentHeader() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);
        Response response = client.postWithHeaders(Endpoints.OFFER, request,
                Map.of("x-correlation-id", HEADER_CORRELATION_ID));

        log.info("Status without X-Environment: {}", response.getStatusCode());
    }

    @Test
    @Order(7)
    @RetryOnStatusCode
    @Story("Create Offer - Response Time")
    @Description("Verify offer API response time is within 30 seconds")
    @Severity(SeverityLevel.CRITICAL)
    public void testOfferResponseTime() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);
        Response response = client.postWithHeaders(Endpoints.OFFER, request, headers);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        ResponseValidator.validateResponseTime(response, TestConstants.MAX_RESPONSE_TIME_LONG);
    }
}
