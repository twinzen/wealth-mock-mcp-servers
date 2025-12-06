package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Value;

@Value
public class CancelOrderRequest {
    @NotBlank
    @Size(max = 32)
    String customerNumber;

    @Size(max = 256)
    String reason;
}
