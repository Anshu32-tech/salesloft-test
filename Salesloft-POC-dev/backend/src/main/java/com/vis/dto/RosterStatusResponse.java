package com.vis.dto;

import lombok.Data;

import java.util.List;

@Data
public class RosterStatusResponse {

    private Long rosterId;
    private String status;
    private Integer version;
    private List<StatusHistoryEntry> statusHistory;
}
