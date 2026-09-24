package com.vis.dto;

import lombok.Data;

@Data
public class PublishResponse {

    private Long rosterId;
    private String status;
    private Integer version;
    private String publishedAt;
    private Long publishedBy;
}
