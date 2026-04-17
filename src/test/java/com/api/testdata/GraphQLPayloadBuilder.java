package com.api.testdata;

import com.api.utils.GraphQLUtils;
import io.qameta.allure.Step;

import java.util.Map;

public final class GraphQLPayloadBuilder {

    private GraphQLPayloadBuilder() {}

    private static final class CartQueryHolder {
        private static final String INSTANCE = GraphQLUtils.loadQuery("getCart.graphql");
    }

    public static String getCartQuery() {
        return CartQueryHolder.INSTANCE;
    }

    @Step("Build GraphQL getCart payload for cartId: {cartId}")
    public static Map<String, Object> getCartPayload(String cartId) {
        return GraphQLUtils.buildPayload(getCartQuery(), Map.of("cartId", cartId));
    }
}
