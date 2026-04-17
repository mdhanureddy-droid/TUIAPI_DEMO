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
import com.api.models.User;
import com.api.models.UserResponse;
import com.api.testdata.UserDataBuilder;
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

@Log4j2
@Epic("User Management API")
@Feature("CRUD Operations")
@Listeners({TestOrderListener.class, TestLifecycleListener.class, RetryTransformer.class})
public class UserTests extends BaseTest {

    private static final String JSON_PATH_PAGE = "page";
    private static final String JSON_PATH_DATA = "data";
    private static final String JSON_PATH_FIRST_EMAIL = "data[0].email";
    private static final String JSON_PATH_NAME = "name";
    private static final String JSON_PATH_JOB = "job";
    private static final String JSON_PATH_ID = "id";
    private static final String JSON_PATH_CREATED_AT = "createdAt";
    private static final String JSON_PATH_UPDATED_AT = "updatedAt";

    private RestClient client;
    private String createdUserId;

    @BeforeClass(alwaysRun = true)
    public void init() {
        client = new RestClient(SpecFactory.userApiSpec());
    }

    @Test
    @Order(1)
    @RetryOnStatusCode
    @Story("Get Users")
    @Description("Verify GET users list returns 200 with valid data and pagination metadata")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetUsers() {
        Response response = client.get(Endpoints.USERS, Map.of(JSON_PATH_PAGE, TestConstants.DEFAULT_PAGE));

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body(JSON_PATH_PAGE, equalTo(TestConstants.DEFAULT_PAGE))
                .body("per_page", notNullValue())
                .body("total", notNullValue())
                .body("total_pages", notNullValue())
                .body(JSON_PATH_DATA, is(not(empty())))
                .body("data[0].id", notNullValue())
                .body(JSON_PATH_FIRST_EMAIL, matchesPattern(TestConstants.EMAIL_REGEX))
                .body("data[0].first_name", notNullValue())
                .body("data[0].last_name", notNullValue())
                .body("support.url", notNullValue());
        ResponseValidator.validateResponseTime(response, TestConstants.MAX_RESPONSE_TIME_SHORT);
    }

    @Test
    @Order(2)
    @RetryOnStatusCode
    @Story("Create User")
    @Description("Verify POST creates a new user with echoed fields, id, and createdAt timestamp")
    @Severity(SeverityLevel.BLOCKER)
    public void testCreateUser() {
        Response response = client.post(Endpoints.USERS, UserDataBuilder.createUser());

        ResponseValidator.validateStatusCode(response, HttpStatus.CREATED);
        response.then()
                .body(JSON_PATH_NAME, equalTo("morpheus"))
                .body(JSON_PATH_JOB, equalTo("leader"))
                .body(JSON_PATH_ID, not(emptyOrNullString()))
                .body(JSON_PATH_CREATED_AT, matchesPattern(TestConstants.ISO_DATETIME_REGEX));

        createdUserId = response.as(UserResponse.class).getId();
        log.info("Created user ID: {}", createdUserId);
    }

    @Test
    @Order(3)
    @RetryOnStatusCode
    @Story("Update User")
    @Description("Verify PUT updates user, echoes updated fields, and returns updatedAt timestamp")
    @Severity(SeverityLevel.NORMAL)
    public void testUpdateUser() {
        Response response = client.put(Endpoints.USERS + "/" + createdUserId, UserDataBuilder.updateUser());

        ResponseValidator.validateStatusCode(response, HttpStatus.OK);
        response.then()
                .body(JSON_PATH_NAME, equalTo("morpheus"))
                .body(JSON_PATH_JOB, equalTo("zion resident"))
                .body(JSON_PATH_UPDATED_AT, matchesPattern(TestConstants.ISO_DATETIME_REGEX));
    }

    @Test
    @Order(4)
    @RetryOnStatusCode
    @Story("Delete User")
    @Description("Verify DELETE removes user, returns 204 with empty body")
    @Severity(SeverityLevel.CRITICAL)
    public void testDeleteUser() {
        Response response = client.delete(Endpoints.USERS + "/" + createdUserId);

        ResponseValidator.validateStatusCode(response, HttpStatus.NO_CONTENT);
        ResponseValidator.validateResponseBodyEmpty(response);
    }

    @Test
    @Order(5)
    @RetryOnStatusCode
    @Story("Create User from JSON file")
    @Description("Verify user creation from JSON echoes all fields and returns id + createdAt")
    @Severity(SeverityLevel.NORMAL)
    public void testCreateUserFromTestData() {
        User user = JsonUtils.readTestData("create_user.json", User.class);
        Response response = client.post(Endpoints.USERS, user);

        ResponseValidator.validateStatusCode(response, HttpStatus.CREATED);
        response.then()
                .body(JSON_PATH_NAME, equalTo("morpheus"))
                .body(JSON_PATH_JOB, equalTo("leader"))
                .body(JSON_PATH_ID, not(emptyOrNullString()))
                .body(JSON_PATH_CREATED_AT, notNullValue());
    }

    @Test
    @Order(6)
    @Story("Get Single User")
    @Description("Verify GET non-existent user returns 404")
    @Severity(SeverityLevel.NORMAL)
    public void testGetNonExistentUser() {
        Response response = client.get(Endpoints.USERS + "/" + TestConstants.NON_EXISTENT_USER_ID);

        ResponseValidator.validateStatusCode(response, HttpStatus.NOT_FOUND);
        ResponseValidator.validateContentType(response, TestConstants.JSON_CONTENT_TYPE);
    }
}
