package com.vis.dto;

import lombok.Data;

import java.util.Map;

@Data
public class LangGraphAgentResponse {

    private Map<String, Object> result;
    private String status;
}