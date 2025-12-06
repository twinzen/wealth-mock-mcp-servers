package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class UpdateOrderRequest {
    @NotBlank
    @Size(max = 32)
    String customerNumber;

    @DecimalMin(value = "0.0001", inclusive = false)
    BigDecimal quantity;

    @DecimalMin(value = "0.01", inclusive = false)
    BigDecimal limitPrice;

    OrderStatus status;
}
