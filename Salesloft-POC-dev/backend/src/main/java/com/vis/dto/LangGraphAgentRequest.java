package com.vis.dto;

import lombok.Data;

import java.util.Map;

@Data
public class LangGraphAgentRequest {

    private Map<String, Object> input;
}