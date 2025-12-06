package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class HoldingResponse {
    String symbol;
    String name;
    BigDecimal quantity;
    BigDecimal averagePrice;
    BigDecimal marketPrice;
    BigDecimal marketValue;
    BigDecimal unrealizedGain;
}
