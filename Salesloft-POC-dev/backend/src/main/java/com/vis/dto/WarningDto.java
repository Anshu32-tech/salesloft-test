package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarningDto {

    private Long warningId;
    private String ruleReference;
    private String description;
}