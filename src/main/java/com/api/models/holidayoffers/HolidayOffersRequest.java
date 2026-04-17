package com.api.models.holidayoffers;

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
public class HolidayOffersRequest {
    private List<Integer> alternateDurations;
    private List<Filter> filters;
    private Integer numberOfNights;
    private List<Location> from;
    private List<Location> to;
    private DateRange dateRange;
    private List<UnitAllocation> unitAllocations;
    private List<Traveller> travellers;
    private String commercialProductType;
    private String sortBy;
    private Integer pageSize;
    private Integer pageNumber;
    private MetaInformation metaInformation;
}
