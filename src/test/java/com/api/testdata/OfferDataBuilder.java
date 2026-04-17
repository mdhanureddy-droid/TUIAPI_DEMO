package com.api.testdata;

import com.api.models.offer.*;
import io.qameta.allure.Step;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class OfferDataBuilder {

    private OfferDataBuilder() {}

    public static List<TravellerRef> travellerRefs(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> TravellerRef.builder().id(String.valueOf(i)).build())
                .toList();
    }

    public static List<TravellerRef> defaultTravellerRefs() {
        return travellerRefs(4);
    }

    public static List<HolidayTraveller> defaultTravellers() {
        return Stream.of(
                HolidayTraveller.builder().id("1").type("ADULT").age(30),
                HolidayTraveller.builder().id("2").type("ADULT").age(30),
                HolidayTraveller.builder().id("3").type("CHILD").age(2),
                HolidayTraveller.builder().id("4").type("INFANT").age(1)
        ).map(HolidayTraveller.HolidayTravellerBuilder::build).toList();
    }

    public static OfferMetaInformation defaultMeta() {
        return OfferMetaInformation.builder()
                .locale("en-EN").market("GB").brand("TUI_UK")
                .medium("CUSTOMER_UI").businessRelationship("B2C")
                .agent(OfferMetaInformation.Agent.builder().agentId("web-user").build())
                .targetCurrency(OfferMetaInformation.TargetCurrency.builder().code("GBP").build())
                .productType("FLY_AND_STAY")
                .build();
    }

    public static Transport buildFlight(String id, String type, String segId, String journeyId,
                                        String flightNo, String from, String to,
                                        String depDate, String depTime, String arrDate, String arrTime) {
        return Transport.builder()
                .id(id).type(type)
                .segments(List.of(Segment.builder()
                        .id(segId).journeyId(journeyId)
                        .sequence(1).marketingCarrier("TOM").operatingCarrier("TOM")
                        .flightNo(flightNo).departurePoint(from).arrivalPoint(to)
                        .schedule(Schedule.builder()
                                .departureDate(depDate).departureTime(depTime)
                                .arrivalDate(arrDate).arrivalTime(arrTime).build())
                        .cabinClass("Economy").sourcingCategory("CONTRACTED").build()))
                .travellers(defaultTravellerRefs())
                .build();
    }

    public static Transport outboundFlight() {
        return buildFlight(
                "6e3c4c04-6cc7-42de-843e-7c69be858ef6", "OUTBOUND",
                "7268821950/7108913", "TFSLGW5ALGWTFS",
                "TOM4534", "LGW", "TFS",
                "2026-12-25", "08:25", "2026-12-25", "12:50");
    }

    public static Transport inboundFlight() {
        return buildFlight(
                "f74ed7f5-26fa-42c8-93a8-cb33094fd3f0", "INBOUND",
                "7268822011/7108914", "TFSLGW5ATFSLGW",
                "TOM4535", "TFS", "LGW",
                "2027-01-01", "14:10", "2027-01-01", "18:25");
    }

    public static List<Transport> defaultTransports() {
        return List.of(outboundFlight(), inboundFlight());
    }

    public static Stay defaultStay() {
        return Stay.builder()
                .accommodation(Stay.Accommodation.builder().code("974991").build())
                .roomBoardRates(List.of(Stay.RoomBoardRate.builder()
                        .boardCode("SC")
                        .room(Stay.Room.builder().type("1BA03").build())
                        .travellers(defaultTravellerRefs()).build()))
                .build();
    }

    public static HolidayPackage defaultPackage() {
        return HolidayPackage.builder()
                .startDate("2026-12-25").endDate("2027-01-01")
                .productId("1125022968/3/723/7")
                .productVariant("SUN_AND_BEACH").numberOfNights(7)
                .build();
    }

    @Step("Build default offer request")
    public static OfferRequest defaultOfferRequest() {
        return OfferRequest.builder()
                .metaInformation(defaultMeta())
                .holiday(Holiday.builder()
                        .transports(defaultTransports())
                        .stays(List.of(defaultStay()))
                        .packages(List.of(defaultPackage()))
                        .travellers(defaultTravellers())
                        .build())
                .build();
    }
}
