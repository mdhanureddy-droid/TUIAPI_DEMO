package com.api.constants;

public final class TestConstants {

    private TestConstants() {}

    public static final String JSON_CONTENT_TYPE = "application/json";

    public static final long MAX_RESPONSE_TIME_SHORT = 5_000;
    public static final long MAX_RESPONSE_TIME_MEDIUM = 15_000;
    public static final long MAX_RESPONSE_TIME_LONG = 30_000;

    public static final int DEFAULT_PAGE = 2;

    public static final int MIN_TRANSPORT_COUNT = 2;
    public static final int MIN_TRAVELLER_COUNT = 1;
    public static final int MIN_E2E_TRAVELLER_COUNT = 4;
    public static final double MIN_PRICE_THRESHOLD = 0;

    public static final String TRANSPORT_OUTBOUND = "OUTBOUND";
    public static final String TRANSPORT_INBOUND = "INBOUND";

    public static final String TRAVELLER_ADULT = "ADULT";
    public static final String TRAVELLER_CHILD = "CHILD";
    public static final String TRAVELLER_INFANT = "INFANT";

    public static final String UUID_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    public static final String ISO_DATE_REGEX = "^\\d{4}-\\d{2}-\\d{2}$";
    public static final String ISO_DATETIME_REGEX = "^\\d{4}-\\d{2}-\\d{2}T.*";
    public static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+\\.[\\w.]+$";

    public static final String NON_EXISTENT_USER_ID = "999";
    public static final String NON_EXISTENT_CART_ID = "00000000-0000-0000-0000-000000000000";
    public static final String EMPTY_CART_ID = "";

    public static final int TOKEN_EXPIRY_BUFFER_SECONDS = 60;
    public static final long MILLIS_PER_SECOND = 1000L;
}
