package com.api.utils;

import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@Log4j2
public final class GraphQLUtils {

    private GraphQLUtils() {}

    @Step("Load GraphQL query from: {fileName}")
    public static String loadQuery(String fileName) {
        try (InputStream is = Optional.ofNullable(
                        GraphQLUtils.class.getClassLoader().getResourceAsStream("graphql/" + fileName))
                .orElseThrow(() -> new IllegalStateException("GraphQL file not found: graphql/" + fileName))) {
            String query = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            log.debug("Loaded GraphQL query from: {}", fileName);
            return query;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to load GraphQL query: {}", fileName, e);
            throw new IllegalStateException("GraphQL query load failed: " + fileName, e);
        }
    }

    public static Map<String, Object> buildPayload(String query) {
        return Map.of("query", query);
    }

    public static Map<String, Object> buildPayload(String query, Map<String, Object> variables) {
        return Map.of("query", query, "variables", variables);
    }
}
