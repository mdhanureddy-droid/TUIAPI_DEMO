package com.api.tests;

import com.api.annotations.Order;
import com.api.annotations.RetryOnStatusCode;
import com.api.base.BaseTest;
import com.api.base.RestClient;
import com.api.base.SpecFactory;
import com.api.constants.HttpStatus;
import com.api.constants.TestConstants;
import com.api.endpoints.Endpoints;
import com.api.listeners.TestLifecycleListener;
import com.api.listeners.TestOrderListener;
import com.api.listeners.RetryTransformer;
import com.api.models.holidayoffers.HolidayOffersRequest;
import com.api.models.offer.OfferRequest;
import com.api.testdata.GraphQLPayloadBuilder;
import com.api.utils.*;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@Log4j2
@Epic("E2E Flow")
@Feature("HolidayOffers → OfferAPI → GetCart")
@Listeners({TestOrderListener.class, TestLifecycleListener.class, RetryTransformer.class})
public class E2EFlowTests extends BaseTest {

    private static final String HEADER_CORRELATION_ID = "c55325a1-508c-4bd8-9483-38269602e4f2";
    private static final String HEADER_ENVIRONMENT = "ST3";
    private static final Map<String, String> HOLIDAY_HEADERS = Map.of(
            "x-source-application", "proxy",
            "x-correlation-id", "6c7841db-0197-4cb1-83c8-a049f6a96eb8"
    );

    private RestClient holidayClient;
    private RestClient offerClient;
    private RestClient cartClient;
    private Map<String, String> offerHeaders;
    private Map<String, String> cartHeaders;
    private String offerId;
    private String cartId;

    @BeforeClass(alwaysRun = true)
    public void init() {
        super.setup();
        holidayClient = new RestClient(requestSpec);
        offerClient = new RestClient(SpecFactory.offerApiSpec());
        cartClient = new RestClient(SpecFactory.cartGraphqlSpec());

        String bearerToken = SpecFactory.bearerToken();
        offerHeaders = Map.of(
                "x-correlation-id", HEADER_CORRELATION_ID,
                "X-Environment", HEADER_ENVIRONMENT,
                "Authorization", bearerToken
        );
        cartHeaders = Map.of("Authorization", bearerToken);
    }

    @Test
    @Order(1)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 5000)
    @Story("Step 1 - Search Holiday Offers")
    @Severity(SeverityLevel.BLOCKER)
    public void testSearchHolidayOffers() {
        HolidayOffersRequest request = JsonUtils.readTestData(
                "holiday_offers_search.json", HolidayOffersRequest.class);

        Response response = holidayClient.postWithHeaders(Endpoints.HOLIDAY_OFFERS, request, HOLIDAY_HEADERS);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);

        response.then()
                .body("holidays.offers", is(not(empty())))
                .body("holidays.offers[0].id", not(emptyOrNullString()));

        offerId = response.jsonPath().getString("holidays.offers[0].id");
        log.info("Step 1 complete: offerId = {}", offerId);
    }

    @Test(dependsOnMethods = "testSearchHolidayOffers")
    @Order(2)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 5000)
    @Story("Step 2 - Create Offer via OfferAPI")
    @Severity(SeverityLevel.BLOCKER)
    public void testCreateOffer() {
        OfferRequest request = JsonUtils.readTestData("offer_request.json", OfferRequest.class);

        Response response = offerClient.postWithHeaders(Endpoints.OFFER, request, offerHeaders);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body("cartId", matchesPattern(TestConstants.UUID_REGEX))
                .body("messages", empty());

        cartId = response.jsonPath().getString("cartId");
        log.info("Step 2 complete: cartId = {}", cartId);
    }

    @Test(dependsOnMethods = "testCreateOffer")
    @Order(3)
    @RetryOnStatusCode(maxRetries = 3, delayMs = 5000)
    @Story("Step 3 - Get Cart Details")
    @Severity(SeverityLevel.BLOCKER)
    public void testGetCartDetails() {
        Response response = cartClient.postWithHeaders(
                Endpoints.GRAPHQL, GraphQLPayloadBuilder.getCartPayload(cartId), cartHeaders);

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body("errors", nullValue())
                .body("data.cart", notNullValue())
                .body("data.cart.id", equalTo(cartId))
                .body("data.cart.lastUpdatedTime", notNullValue())
                .body("data.cart.holiday", notNullValue())
                .body("data.cart.holiday.transports", hasSize(greaterThanOrEqualTo(TestConstants.MIN_TRANSPORT_COUNT)))
                .body("data.cart.holiday.transports.type",
                        hasItems(TestConstants.TRANSPORT_OUTBOUND, TestConstants.TRANSPORT_INBOUND))
                .body("data.cart.holiday.stays", notNullValue())
                .body("data.cart.holiday.travellers",
                        hasSize(greaterThanOrEqualTo(TestConstants.MIN_E2E_TRAVELLER_COUNT)))
                .body("data.cart.holiday.travellers.type", hasItem(TestConstants.TRAVELLER_ADULT))
                .body("data.cart.holiday.packages", notNullValue())
                .body("data.cart.holiday.deposits", notNullValue())
                .body("data.cart.priceSummary.holidayTotalPrice.amount", greaterThan(0f))
                .body("data.cart.priceSummary.holidayTotalPrice.currency.code", notNullValue())
                .body("data.cart.metaInformation[0].market", notNullValue())
                .body("data.cart.metaInformation[0].brand", notNullValue());

        log.info("Step 3 complete: cart {} fully validated", cartId);
    }
}
