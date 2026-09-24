package com.vis.dto;

import lombok.Data;

@Data
public class StatusHistoryEntry {

    private String status;
    private String changedAt;
    private Long changedBy;
}
