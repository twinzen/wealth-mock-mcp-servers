package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductMcpTools {

    private final ProductService productService;

    @Tool(name = "list_stocks", description = "Get the curated stock list with summary information (max 10 entries).")
    public List<StockSummaryResponse> listStocks() {
        return productService.getStockSummaries();
    }

    @Tool(name = "get_stock_detail", description = "Fetch detailed fundamentals for a specific stock symbol.")
    public StockDetailResponse getStockDetail(String symbol) {
        return productService.getStockDetail(symbol);
    }
}
