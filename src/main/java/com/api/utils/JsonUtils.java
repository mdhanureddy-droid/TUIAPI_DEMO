package com.api.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;

import java.io.InputStream;
import java.util.Optional;

@Log4j2
public final class JsonUtils {

    private JsonUtils() {}

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Step("Load test data from: {fileName}")
    public static <T> T readTestData(String fileName, Class<T> clazz) {
        try (InputStream is = Optional.ofNullable(
                        JsonUtils.class.getClassLoader().getResourceAsStream("testdata/" + fileName))
                .orElseThrow(() -> new IllegalStateException("Test data file not found: testdata/" + fileName))) {
            T data = MAPPER.readValue(is, clazz);
            log.debug("Loaded test data from: {}", fileName);
            return data;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to read test data: {}", fileName, e);
            throw new IllegalStateException("Test data load failed: " + fileName, e);
        }
    }

    @Step("Load JSON node from: {fileName}")
    public static JsonNode readJsonNode(String fileName) {
        try (InputStream is = Optional.ofNullable(
                        JsonUtils.class.getClassLoader().getResourceAsStream("testdata/" + fileName))
                .orElseThrow(() -> new IllegalStateException("JSON file not found: testdata/" + fileName))) {
            return MAPPER.readTree(is);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to read JSON: {}", fileName, e);
            throw new IllegalStateException("JSON load failed: " + fileName, e);
        }
    }

    public static String toJson(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            throw new IllegalStateException("Serialization failed", e);
        }
    }
}
