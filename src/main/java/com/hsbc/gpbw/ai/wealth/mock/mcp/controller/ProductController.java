package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<StockSummaryResponse> getStocks() {
        return productService.getStockSummaries();
    }

    @GetMapping("/{symbol}")
    public StockDetailResponse getStock(@PathVariable String symbol) {
        return productService.getStockDetail(symbol);
    }
}
