package com.api.models.offer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Segment {
    private String id;
    private String journeyId;
    private Integer sequence;
    private String marketingCarrier;
    private String operatingCarrier;
    private String flightNo;
    private String departurePoint;
    private String arrivalPoint;
    private Schedule schedule;
    private List<Object> legs;
    private String cabinClass;
    private String sourcingCategory;
}
