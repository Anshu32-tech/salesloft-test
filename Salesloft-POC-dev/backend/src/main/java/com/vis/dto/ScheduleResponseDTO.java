package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleResponseDTO {

    private List<ShiftDetailDTO> shifts;
    private Integer totalCount;
    private String dateRangeStart;
    private String dateRangeEnd;
}