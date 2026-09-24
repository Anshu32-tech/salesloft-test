package com.vis.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class HolidayListResponse {

    private List<HolidayResponse> holidays;
    private Integer total;
    private Integer page;

    @JsonProperty("page_size")
    private Integer pageSize;
}