package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class PlaceOrderRequest {
    @NotBlank
    @Size(max = 32)
    String customerNumber;

    @NotBlank
    @Size(max = 16)
    String symbol;

    @NotNull
    OrderSide side;

    @NotNull
    OrderType type;

    @NotNull
    @DecimalMin(value = "0.0001", inclusive = false)
    BigDecimal quantity;

    @DecimalMin(value = "0.01", inclusive = false)
    BigDecimal limitPrice;
}
