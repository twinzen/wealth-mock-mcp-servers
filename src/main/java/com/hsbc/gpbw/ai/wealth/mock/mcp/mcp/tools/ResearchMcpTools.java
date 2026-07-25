package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ResearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ResearchMcpTools {

    private final ResearchService researchService;

    @Tool(name = "get_stock_research_report", description = "Fetch the latest analyst research report for a stock symbol, including rating (BUY/HOLD/SELL), target price, and company fundamentals.")
    public StockResearchReportResponse getStockResearchReport(String symbol) {
        return researchService.getResearchReport(symbol);
    }
}
