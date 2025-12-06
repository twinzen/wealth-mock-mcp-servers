package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProductServiceIntegrationTest {

    @Autowired
    private ProductService productService;

    @Test
    void shouldReturnStockSummaries() {
        List<StockSummaryResponse> stocks = productService.getStockSummaries();
        assertThat(stocks).isNotEmpty();
        assertThat(stocks).hasSizeLessThanOrEqualTo(10);
    }

    @Test
    void shouldReturnStockDetail() {
        StockDetailResponse response = productService.getStockDetail("AAPL");
        assertThat(response.getSymbol()).isEqualTo("AAPL");
        assertThat(response.getLastPrice()).isNotNull();
    }
}
