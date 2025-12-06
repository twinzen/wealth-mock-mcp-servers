package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class BuyingPowerResponse {
    String customerNumber;
    BigDecimal buyingPower;
}
