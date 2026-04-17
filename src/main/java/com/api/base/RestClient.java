package com.api.base;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.log4j.Log4j2;

import java.util.Map;

import static io.restassured.RestAssured.given;

@Log4j2
public class RestClient {

    private final RequestSpecification requestSpec;

    public RestClient(RequestSpecification requestSpec) {
        this.requestSpec = requestSpec;
    }

    @Step("GET {path}")
    public Response get(String path) {
        log.info("GET {}", path);
        return given().spec(requestSpec).get(path);
    }

    @Step("GET {path} with query params")
    public Response get(String path, Map<String, ?> queryParams) {
        log.info("GET {} with params: {}", path, queryParams);
        return given().spec(requestSpec).queryParams(queryParams).get(path);
    }

    @Step("POST {path}")
    public Response post(String path, Object body) {
        log.info("POST {}", path);
        return given().spec(requestSpec).body(body).post(path);
    }

    @Step("PUT {path}")
    public Response put(String path, Object body) {
        log.info("PUT {}", path);
        return given().spec(requestSpec).body(body).put(path);
    }

    @Step("PATCH {path}")
    public Response patch(String path, Object body) {
        log.info("PATCH {}", path);
        return given().spec(requestSpec).body(body).patch(path);
    }

    @Step("DELETE {path}")
    public Response delete(String path) {
        log.info("DELETE {}", path);
        return given().spec(requestSpec).delete(path);
    }

    @Step("POST {path} with custom headers")
    public Response postWithHeaders(String path, Object body, Map<String, String> headers) {
        log.info("POST {} with custom headers", path);
        return given().spec(requestSpec).headers(headers).body(body).post(path);
    }
}
