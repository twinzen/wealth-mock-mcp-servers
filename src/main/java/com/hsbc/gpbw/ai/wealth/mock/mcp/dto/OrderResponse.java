package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class OrderResponse {
    Long id;
    String customerNumber;
    String symbol;
    OrderSide side;
    OrderType type;
    OrderStatus status;
    BigDecimal quantity;
    BigDecimal filledQuantity;
    BigDecimal limitPrice;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
