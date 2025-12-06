package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(RestExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void getStocksReturnsSummaryList() throws Exception {
        List<StockSummaryResponse> summaries = List.of(
                StockSummaryResponse.builder()
                        .symbol("AAPL")
                        .name("Apple")
                        .exchange("NASDAQ")
                        .sector("Technology")
                        .lastPrice(BigDecimal.TEN)
                        .build());
        Mockito.when(productService.getStockSummaries()).thenReturn(summaries);

        mockMvc.perform(get("/api/stocks").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"))
                .andExpect(jsonPath("$[0].lastPrice").value(10));

        verify(productService).getStockSummaries();
    }

    @Test
    void getStockReturnsDetail() throws Exception {
        StockDetailResponse response = StockDetailResponse.builder()
                .symbol("AAPL")
                .name("Apple")
                .exchange("NASDAQ")
                .sector("Technology")
                .industry("Consumer Electronics")
                .description("Apple Inc.")
                .lastPrice(BigDecimal.ONE)
                .dayChange(BigDecimal.ZERO)
                .dayChangePercent(BigDecimal.ZERO)
                .lastUpdated(LocalDateTime.of(2024, 1, 1, 0, 0))
                .build();
        Mockito.when(productService.getStockDetail(anyString())).thenReturn(response);

        mockMvc.perform(get("/api/stocks/AAPL").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("AAPL"))
                .andExpect(jsonPath("$.description").value("Apple Inc."));

        verify(productService).getStockDetail(eq("AAPL"));
    }
}
