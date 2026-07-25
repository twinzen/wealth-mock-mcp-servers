package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class StockResearchReportResponse {
    String symbol;
    String companyName;
    String analystFirm;
    String rating;
    BigDecimal targetPrice;
    LocalDate reportDate;
    String summary;
    BigDecimal marketCap;
    BigDecimal peRatio;
    BigDecimal epsTtm;
    BigDecimal dividendYieldPercent;
    BigDecimal weekHigh52;
    BigDecimal weekLow52;
}
