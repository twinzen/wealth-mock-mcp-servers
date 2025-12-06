package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.HoldingResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PortfolioMcpTools {

    private final PortfolioService portfolioService;

    @Tool(name = "get_holdings", description = "Retrieve current holdings for a specific customer.")
    public List<HoldingResponse> getHoldings(String customerNumber) {
        return portfolioService.getHoldings(customerNumber);
    }
}
