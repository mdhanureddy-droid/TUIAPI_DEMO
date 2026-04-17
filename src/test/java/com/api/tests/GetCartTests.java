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
import com.api.testdata.GraphQLPayloadBuilder;
import com.api.utils.JsonUtils;
import com.api.utils.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;
import org.testng.annotations.*;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.hamcrest.Matchers.*;

@Log4j2
@Epic("Unified Cart API")
@Feature("GraphQL - getCart")
@Listeners({TestOrderListener.class, TestLifecycleListener.class, RetryTransformer.class})
public class GetCartTests {

    private static final String CART_ROOT = "data.cart";
    private static final String HOLIDAY = CART_ROOT + ".holiday";
    private static final String TRANSPORTS = HOLIDAY + ".transports";
    private static final String FIRST_TRANSPORT = TRANSPORTS + "[0]";
    private static final String FIRST_SEGMENT = FIRST_TRANSPORT + ".segments[0]";
    private static final String FIRST_STAY = HOLIDAY + ".stays[0]";
    private static final String FIRST_ROOM_RATE = FIRST_STAY + ".roomBoardRates[0]";
    private static final String TRAVELLERS = HOLIDAY + ".travellers";
    private static final String PRICE_SUMMARY = CART_ROOT + ".priceSummary";
    private static final String META = CART_ROOT + ".metaInformation[0]";
    private static final String PACKAGES = HOLIDAY + ".packages";

    private static final String HEADER_CORRELATION_ID = "c55325a1-508c-4bd8-9483-38269602e4f2";
    private static final String HEADER_ENVIRONMENT = "ST3";
    private static final int CART_SETUP_MAX_RETRIES = 3;
    private static final long CART_SETUP_RETRY_DELAY_MS = 5000L;

    private RestClient cartClient;
    private Map<String, String> authHeaders;
    private String validCartId;

    @BeforeClass(alwaysRun = true)
    public void init() {
        String bearerToken = SpecFactory.bearerToken();
        cartClient = new RestClient(SpecFactory.cartGraphqlSpec());
        authHeaders = Map.of("Authorization", bearerToken);

        validCartId = createFreshCartWithRetry(bearerToken);
        Objects.requireNonNull(validCartId,
                "Cart creation failed after " + CART_SETUP_MAX_RETRIES + " attempts — Offer API returned no cartId");
        log.info("Cart GraphQL initialized with cartId: {}", validCartId);
    }

    private String createFreshCartWithRetry(String bearerToken) {
        RestClient offerClient = new RestClient(SpecFactory.offerApiSpec());

        return IntStream.rangeClosed(1, CART_SETUP_MAX_RETRIES)
                .mapToObj(attempt -> attemptCartCreation(offerClient, bearerToken, attempt))
                .flatMap(Optional::stream)
                .findFirst()
                .orElse(null);
    }

    private Optional<String> attemptCartCreation(RestClient offerClient, String bearerToken, int attempt) {
        sleepBetweenRetries(attempt);

        Map<String, String> offerHeaders = Map.of(
                "x-correlation-id", HEADER_CORRELATION_ID,
                "X-Environment", HEADER_ENVIRONMENT,
                "Authorization", bearerToken
        );

        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);

        log.info("Cart setup attempt {}/{}", attempt, CART_SETUP_MAX_RETRIES);
        Response response = offerClient.postWithHeaders(Endpoints.OFFER, request, offerHeaders);

        return Optional.of(response)
                .filter(r -> r.getStatusCode() == HttpStatus.OK)
                .map(r -> r.jsonPath().getString("cartId"))
                .map(cartId -> {
                    log.info("Created fresh cart on attempt {}: {}", attempt, cartId);
                    return cartId;
                })
                .or(() -> {
                    log.warn("Offer API returned status {} on attempt {}/{}",
                            response.getStatusCode(), attempt, CART_SETUP_MAX_RETRIES);
                    return Optional.empty();
                });
    }

    private void sleepBetweenRetries(int attempt) {
        Optional.of(attempt)
                .filter(a -> a > 1)
                .ifPresent(a -> {
                    try {
                        Thread.sleep(CART_SETUP_RETRY_DELAY_MS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
    }

    private Response executeGetCart(String cartId) {
        return cartClient.postWithHeaders(Endpoints.GRAPHQL,
                GraphQLPayloadBuilder.getCartPayload(cartId), authHeaders);
    }

    private Response executeGetCartAndValidate() {
        Response response = executeGetCart(validCartId);
        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        Assert.assertNotNull(response.jsonPath().get(CART_ROOT),
                "Cart " + validCartId + " not found — may have expired");
        return response;
    }

    @Test
    @Order(1)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 3000)
    @Story("Get Cart")
    @Severity(SeverityLevel.BLOCKER)
    public void testGetCartSuccess() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(CART_ROOT + ".id", equalTo(validCartId))
                .body(CART_ROOT + ".lastUpdatedTime", notNullValue());
    }

    @Test
    @Order(2)
    @RetryOnStatusCode
    @Story("Get Cart - No GraphQL Errors")
    @Severity(SeverityLevel.BLOCKER)
    public void testGetCartNoErrors() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body("errors", nullValue())
                .body("data", notNullValue());
    }

    @Test
    @Order(3)
    @RetryOnStatusCode
    @Story("Get Cart - Holiday Structure")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartHolidayStructure() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(HOLIDAY, notNullValue())
                .body(TRANSPORTS, notNullValue())
                .body(HOLIDAY + ".stays", notNullValue())
                .body(TRAVELLERS, notNullValue())
                .body(PACKAGES, notNullValue())
                .body(HOLIDAY + ".deposits", notNullValue());
    }

    @Test
    @Order(4)
    @RetryOnStatusCode
    @Story("Get Cart - Transports")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartTransports() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(TRANSPORTS, hasSize(greaterThanOrEqualTo(TestConstants.MIN_TRANSPORT_COUNT)))
                .body(TRANSPORTS + ".type", hasItems(TestConstants.TRANSPORT_OUTBOUND, TestConstants.TRANSPORT_INBOUND))
                .body(FIRST_TRANSPORT + ".id", notNullValue())
                .body(FIRST_TRANSPORT + ".travellers", is(not(empty())));
    }

    @Test
    @Order(5)
    @RetryOnStatusCode
    @Story("Get Cart - Flight Segments")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartFlightSegments() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(FIRST_TRANSPORT + ".segments", is(not(empty())))
                .body(FIRST_SEGMENT + ".flightNo", notNullValue())
                .body(FIRST_SEGMENT + ".departurePoint", notNullValue())
                .body(FIRST_SEGMENT + ".arrivalPoint", notNullValue())
                .body(FIRST_SEGMENT + ".marketingCarrier", notNullValue())
                .body(FIRST_SEGMENT + ".cabinClass", notNullValue())
                .body(FIRST_SEGMENT + ".schedule.departureDate", matchesPattern(TestConstants.ISO_DATE_REGEX))
                .body(FIRST_SEGMENT + ".schedule.arrivalDate", matchesPattern(TestConstants.ISO_DATE_REGEX));
    }

    @Test
    @Order(6)
    @RetryOnStatusCode
    @Story("Get Cart - Stays")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartStays() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(FIRST_STAY + ".id", notNullValue())
                .body(FIRST_STAY + ".accommodation.code", notNullValue())
                .body(FIRST_ROOM_RATE + ".boardCode", notNullValue())
                .body(FIRST_ROOM_RATE + ".room.type", notNullValue())
                .body(FIRST_ROOM_RATE + ".price.total.amount", notNullValue())
                .body(FIRST_ROOM_RATE + ".price.total.currency.code", notNullValue())
                .body(FIRST_STAY + ".reservationPeriod.checkInDate", matchesPattern(TestConstants.ISO_DATE_REGEX));
    }

    @Test
    @Order(7)
    @RetryOnStatusCode
    @Story("Get Cart - Travellers")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartTravellers() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(TRAVELLERS, hasSize(greaterThanOrEqualTo(TestConstants.MIN_TRAVELLER_COUNT)))
                .body(TRAVELLERS + "[0].id", notNullValue())
                .body(TRAVELLERS + "[0].type", notNullValue())
                .body(TRAVELLERS + ".type", everyItem(
                        is(oneOf(TestConstants.TRAVELLER_ADULT, TestConstants.TRAVELLER_CHILD, TestConstants.TRAVELLER_INFANT))));
    }

    @Test
    @Order(8)
    @RetryOnStatusCode
    @Story("Get Cart - Price Summary")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartPriceSummary() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(PRICE_SUMMARY, notNullValue())
                .body(PRICE_SUMMARY + ".holidayTotalPrice.amount", greaterThan(0f))
                .body(PRICE_SUMMARY + ".holidayTotalPrice.currency.code", notNullValue())
                .body(PRICE_SUMMARY + ".holidayTotalPricePerPerson.amount", greaterThan(0f));
    }

    @Test
    @Order(9)
    @RetryOnStatusCode
    @Story("Get Cart - Meta Information")
    @Severity(SeverityLevel.NORMAL)
    public void testGetCartMetaInformation() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(META + ".market", notNullValue())
                .body(META + ".brand", notNullValue())
                .body(META + ".medium", notNullValue())
                .body(META + ".locale", notNullValue())
                .body(META + ".targetCurrency.code", notNullValue())
                .body(META + ".productType", notNullValue());
    }

    @Test
    @Order(10)
    @RetryOnStatusCode
    @Story("Get Cart - Packages")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartPackages() {
        Response response = executeGetCartAndValidate();

        response.then()
                .body(PACKAGES, is(not(empty())))
                .body(PACKAGES + "[0].startDate", matchesPattern(TestConstants.ISO_DATE_REGEX))
                .body(PACKAGES + "[0].endDate", matchesPattern(TestConstants.ISO_DATE_REGEX))
                .body(PACKAGES + "[0].elements", notNullValue());
    }

    @Test
    @Order(11)
    @Story("Get Cart - Invalid Cart ID")
    @Severity(SeverityLevel.NORMAL)
    public void testGetCartInvalidCartId() {
        Response response = executeGetCart(TestConstants.NON_EXISTENT_CART_ID);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then().body(CART_ROOT, anyOf(nullValue(), notNullValue()));
    }

    @Test
    @Order(12)
    @Story("Get Cart - Empty Cart ID")
    @Severity(SeverityLevel.NORMAL)
    public void testGetCartEmptyCartId() {
        Response response = executeGetCart(TestConstants.EMPTY_CART_ID);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then().body("errors", notNullValue());
    }

    @Test
    @Order(13)
    @RetryOnStatusCode
    @Story("Get Cart - Response Time")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetCartResponseTime() {
        Response response = executeGetCartAndValidate();

        ResponseValidator.validateResponseTime(response, TestConstants.MAX_RESPONSE_TIME_MEDIUM);
    }
}
