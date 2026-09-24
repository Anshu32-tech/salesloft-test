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
public class ShiftListResponse {

    private List<?> shifts;
    private Integer totalCount;
    private Object weekStart;
    private Object weekEnd;
}