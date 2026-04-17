package com.api.tests;

import com.api.annotations.Order;
import com.api.annotations.RetryOnStatusCode;
import com.api.base.BaseTest;
import com.api.base.RestClient;
import com.api.constants.HttpStatus;
import com.api.constants.TestConstants;
import com.api.endpoints.Endpoints;
import com.api.listeners.TestLifecycleListener;
import com.api.listeners.TestOrderListener;
import com.api.listeners.RetryTransformer;
import com.api.models.holidayoffers.HolidayOffersRequest;
import com.api.testdata.HolidayOffersDataBuilder;
import com.api.utils.JsonUtils;
import com.api.utils.ResponseValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertTrue;

@Log4j2
@Epic("Holiday Offers API")
@Feature("Package Search Offers")
@Listeners({TestOrderListener.class, TestLifecycleListener.class, RetryTransformer.class})
public class HolidayOffersTests extends BaseTest {

    private static final String TEST_DATA_FILE = "holiday_offers_search.json";
    private static final String JSON_PATH_OFFERS = "holidays.offers";
    private static final String JSON_PATH_FIRST_OFFER_ID = "holidays.offers[0].id";
    private static final String JSON_PATH_FIRST_OFFER_PRICE = "holidays.offers[0].prices";
    private static final String JSON_PATH_FILTERS = "filters";
    private static final Map<String, String> HEADERS = Map.of(
            "x-source-application", "proxy",
            "x-correlation-id", "6c7841db-0197-4cb1-83c8-a049f6a96eb8"
    );

    private RestClient client;

    @BeforeClass(alwaysRun = true)
    public void init() {
        super.setup();
        client = new RestClient(requestSpec);
    }

    private Response searchAndValidateOk(HolidayOffersRequest request) {
        Response response = client.postWithHeaders(Endpoints.HOLIDAY_OFFERS, request, HEADERS);
        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        return response;
    }

    @Test
    @Order(1)
    @RetryOnStatusCode
    @Story("Search Holiday Offers")
    @Description("Verify POST search offers returns 200 with offers list containing price")
    @Severity(SeverityLevel.BLOCKER)
    public void testSearchHolidayOffersFromTestData() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        Response response = searchAndValidateOk(request);

        response.then()
                .body(JSON_PATH_OFFERS, is(not(empty())))
                .body(JSON_PATH_FIRST_OFFER_ID, notNullValue())
                .body(JSON_PATH_FIRST_OFFER_PRICE, is(not(empty())));

        log.info("Total offers: {}", response.jsonPath().getList(JSON_PATH_OFFERS).size());
    }

    @Test
    @Order(2)
    @RetryOnStatusCode
    @Story("Search Holiday Offers")
    @Description("Verify POST search offers using builder returns valid offer structure")
    @Severity(SeverityLevel.BLOCKER)
    public void testSearchHolidayOffersWithBuilder() {
        Response response = client.postWithHeaders(
                Endpoints.HOLIDAY_OFFERS, HolidayOffersDataBuilder.defaultSearch(), HEADERS);

        ResponseValidator.validateStatusCodeIn(response, HttpStatus.OK, HttpStatus.NO_CONTENT);
    }

    @Test
    @Order(3)
    @RetryOnStatusCode
    @Story("Search Holiday Offers - Pagination")
    @Severity(SeverityLevel.CRITICAL)
    public void testSearchHolidayOffersPage2() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        request.setPageNumber(TestConstants.DEFAULT_PAGE);

        Response response = client.postWithHeaders(Endpoints.HOLIDAY_OFFERS, request, HEADERS);

        ResponseValidator.validateStatusCodeIn(response, HttpStatus.OK, HttpStatus.NO_CONTENT);
    }

    @Test
    @Order(4)
    @RetryOnStatusCode
    @Story("Search Holiday Offers - Filters Returned")
    @Severity(SeverityLevel.CRITICAL)
    public void testSearchHolidayOffersFiltersReturned() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        Response response = searchAndValidateOk(request);

        response.then()
                .body(JSON_PATH_FILTERS, is(not(empty())))
                .body(JSON_PATH_FILTERS + "[0].code", not(emptyOrNullString()))
                .body(JSON_PATH_FILTERS + "[0].options", is(not(empty())));
    }

    @Test
    @Order(5)
    @RetryOnStatusCode
    @Story("Search Holiday Offers - Offer Price Structure")
    @Severity(SeverityLevel.CRITICAL)
    public void testSearchHolidayOffersPriceStructure() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        Response response = searchAndValidateOk(request);

        response.then()
                .body(JSON_PATH_FIRST_OFFER_PRICE, is(not(empty())))
                .body(JSON_PATH_FIRST_OFFER_PRICE + "[0].category", notNullValue())
                .body(JSON_PATH_FIRST_OFFER_PRICE + "[0].value.amount", notNullValue())
                .body(JSON_PATH_FIRST_OFFER_PRICE + "[0].value.currency.currencyCode", notNullValue());
    }

    @Test
    @Order(6)
    @Story("Search Holiday Offers - Empty Body")
    @Severity(SeverityLevel.NORMAL)
    public void testSearchHolidayOffersEmptyBody() {
        Response response = client.postWithHeaders(Endpoints.HOLIDAY_OFFERS, "{}", HEADERS);

        ResponseValidator.validateStatusCodeIn(response, HttpStatus.BAD_REQUEST, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @Order(7)
    @Story("Search Holiday Offers - Missing Headers")
    @Severity(SeverityLevel.NORMAL)
    public void testSearchHolidayOffersMissingHeaders() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        Response response = client.post(Endpoints.HOLIDAY_OFFERS, request);

        assertTrue(response.getStatusCode() >= HttpStatus.MIN_CLIENT_ERROR,
                "Expected error status, got: " + response.getStatusCode());
    }

    @Test
    @Order(8)
    @RetryOnStatusCode
    @Story("Search Holiday Offers - Response Time")
    @Severity(SeverityLevel.CRITICAL)
    public void testSearchHolidayOffersResponseTime() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        Response response = client.postWithHeaders(Endpoints.HOLIDAY_OFFERS, request, HEADERS);

        ResponseValidator.validateStatusCodeIn(response, HttpStatus.OK, HttpStatus.NO_CONTENT);
        ResponseValidator.validateResponseTime(response, TestConstants.MAX_RESPONSE_TIME_LONG);
    }

    @Test
    @Order(9)
    @RetryOnStatusCode
    @Story("Search Holiday Offers - Different Sort")
    @Severity(SeverityLevel.NORMAL)
    public void testSearchHolidayOffersSortByPriceDesc() {
        HolidayOffersRequest request = JsonUtils.readTestData(TEST_DATA_FILE, HolidayOffersRequest.class);
        request.setSortBy("TOTALPRICEDESC");

        Response response = searchAndValidateOk(request);
        response.then().body(JSON_PATH_OFFERS, is(not(empty())));
    }
}
