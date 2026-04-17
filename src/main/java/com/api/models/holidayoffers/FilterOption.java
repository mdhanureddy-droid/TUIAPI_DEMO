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
public class FilterOption {
    private String code;
    private Boolean selected;
    private Integer count;
    private Boolean available;
    private String value;
    private List<FilterOption> options;
    private String type;
    private String description;
    private String shortDescription;
}
