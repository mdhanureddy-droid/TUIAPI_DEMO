package com.api.utils;

import com.api.constants.HttpStatus;
import com.api.constants.TestConstants;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;

@Log4j2
public final class AuthManager {

    private AuthManager() {}

    private static String cachedToken;
    private static long tokenExpiryTime;

    @Step("Acquire OAuth2 access token")
    public static synchronized String getAccessToken() {
        return Optional.ofNullable(cachedToken)
                .filter(StringUtils::isNotBlank)
                .filter(token -> System.currentTimeMillis() < tokenExpiryTime)
                .orElseGet(AuthManager::fetchNewToken);
    }

    private static String fetchNewToken() {
        String tokenUrl = ConfigManager.getOAuth2TokenUrl();
        String clientId = ConfigManager.getOAuth2ClientId();
        String clientSecret = ConfigManager.getOAuth2ClientSecret();

        Optional.of(Stream.of(tokenUrl, clientId, clientSecret))
                .filter(s -> s.allMatch(StringUtils::isNotBlank))
                .orElseThrow(() -> new IllegalStateException(
                        "OAuth2 credentials not configured. Set env vars: OAUTH2_TOKEN_URL, OAUTH2_CLIENT_ID, OAUTH2_CLIENT_SECRET"));

        log.info("Fetching new OAuth2 token from: {}", tokenUrl);

        Response response = given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", clientId)
                .formParam("client_secret", clientSecret)
                .post(tokenUrl);

        int tokenResponseStatus = response.getStatusCode();
        validateTokenResponse(tokenResponseStatus, response);

        cachedToken = Optional.ofNullable(response.jsonPath().getString("access_token"))
                .filter(StringUtils::isNotBlank)
                .orElseThrow(() -> new IllegalStateException("OAuth2 response missing access_token"));

        int expiresIn = response.jsonPath().getInt("expires_in");
        long bufferMillis = (expiresIn - TestConstants.TOKEN_EXPIRY_BUFFER_SECONDS) * TestConstants.MILLIS_PER_SECOND;
        tokenExpiryTime = System.currentTimeMillis() + bufferMillis;

        log.info("OAuth2 token acquired, expires in {}s", expiresIn);
        return cachedToken;
    }

    private static void validateTokenResponse(int statusCode, Response response) {
        Optional.of(statusCode)
                .filter(code -> code == HttpStatus.OK)
                .orElseThrow(() -> new IllegalStateException(
                        "OAuth2 token request failed with status: " + statusCode
                                + " body: " + response.getBody().asString()));
    }
}
