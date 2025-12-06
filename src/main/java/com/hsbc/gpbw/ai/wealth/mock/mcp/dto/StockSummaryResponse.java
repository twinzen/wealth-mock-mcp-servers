package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class StockSummaryResponse {
    String symbol;
    String name;
    String exchange;
    String sector;
    BigDecimal lastPrice;
}
