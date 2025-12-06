package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

@Value
@Builder
public class ApiError {
    LocalDateTime timestamp;
    int status;
    String error;
    String message;
    List<String> details;
}
