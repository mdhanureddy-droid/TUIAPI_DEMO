package com.api.testdata;

import com.api.models.holidayoffers.*;
import io.qameta.allure.Step;

import java.util.List;
import java.util.stream.Stream;

public final class HolidayOffersDataBuilder {

    private HolidayOffersDataBuilder() {}

    public static List<Location> airportsFrom(String... codes) {
        return Stream.of(codes)
                .map(code -> Location.builder().code(code).type("AIRPORT").build())
                .toList();
    }

    public static List<Location> countriesTo(String... codes) {
        return Stream.of(codes)
                .map(code -> Location.builder().code(code).type("COUNTRY").build())
                .toList();
    }

    public static List<Location> londonAirports() {
        return airportsFrom("LGW", "LHR");
    }

    public static List<Traveller> travellers(int[]... idAgePairs) {
        return Stream.of(idAgePairs)
                .map(pair -> Traveller.builder().id(pair[0]).age(pair[1]).build())
                .toList();
    }

    public static List<UnitAllocation> allocations(int[]... paxIdAgeNumberPairs) {
        return Stream.of(paxIdAgeNumberPairs)
                .map(p -> UnitAllocation.builder()
                        .paxId(p[0]).paxAge(p[1]).number(p[2]).unitType("ROOM").build())
                .toList();
    }

    public static Filter filterWithSelectedOptions(String filterCode, String... optionCodes) {
        List<FilterOption> options = Stream.of(optionCodes)
                .map(code -> FilterOption.builder().code(code).selected(true).available(true).build())
                .toList();
        return Filter.builder().code(filterCode).options(options).build();
    }

    public static List<Filter> defaultFilters() {
        return List.of(
                filterWithSelectedOptions("BOARDBASIS", "BB"),
                filterWithSelectedOptions("CARRIER", "TOM")
        );
    }

    public static MetaInformation defaultMeta() {
        return MetaInformation.builder()
                .target("B2C").sourceMarket("UK").brand("TUI_UK")
                .provider("TH").medium("TUI_STORE").locale("en_GB")
                .currency(MetaInformation.Currency.builder().currencyCode("EUR").build())
                .build();
    }

    @Step("Build default holiday offers search request")
    public static HolidayOffersRequest defaultSearch() {
        return HolidayOffersRequest.builder()
                .alternateDurations(List.of(8, 6, 7, 9, 5, 10, 11))
                .numberOfNights(7)
                .from(londonAirports())
                .to(countriesTo("ESP"))
                .dateRange(DateRange.builder().from("2026-08-05").to("2026-08-12").build())
                .unitAllocations(allocations(
                        new int[]{1, 30, 1},
                        new int[]{2, 25, 1}
                ))
                .travellers(travellers(
                        new int[]{1, 30},
                        new int[]{2, 25}
                ))
                .filters(defaultFilters())
                .commercialProductType("SUN_AND_BEACH")
                .sortBy("TOTALPRICEASC")
                .pageSize(50)
                .pageNumber(1)
                .metaInformation(defaultMeta())
                .build();
    }
}
