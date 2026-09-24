package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViolationDetailsResponse {

    private Long rosterId;
    private List<ViolationDto> violations = new ArrayList<>();
}