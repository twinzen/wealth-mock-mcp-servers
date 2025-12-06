package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class StockDetailResponse {
    String symbol;
    String name;
    String exchange;
    String sector;
    String industry;
    String description;
    BigDecimal lastPrice;
    BigDecimal dayChange;
    BigDecimal dayChangePercent;
    LocalDateTime lastUpdated;
}
