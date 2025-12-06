package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockPriceRepository stockPriceRepository;

    @InjectMocks
    private ProductService productService;

    private Stock sampleStock() {
        return Stock.builder()
                .id(1L)
                .symbol("AAPL")
                .name("Apple")
                .exchange("NASDAQ")
                .sector("Technology")
                .industry("Consumer Electronics")
                .description("Apple Inc")
                .build();
    }

    private StockPrice samplePrice(Stock stock) {
        return StockPrice.builder()
                .id(1L)
                .stock(stock)
                .lastPrice(BigDecimal.TEN)
                .dayChange(BigDecimal.ONE)
                .dayChangePercent(BigDecimal.valueOf(1.5))
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Test
    void getStockSummariesMapsCombinedData() {
        Stock stock = sampleStock();
        StockPrice price = samplePrice(stock);
        when(stockRepository.findTop10ByOrderBySymbolAsc()).thenReturn(List.of(stock));
        when(stockPriceRepository.findByStock_SymbolIn(List.of("AAPL"))).thenReturn(List.of(price));

        List<StockSummaryResponse> summaries = productService.getStockSummaries();

        assertThat(summaries).hasSize(1);
        assertThat(summaries.get(0).getLastPrice()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    void getStockSummariesHandlesMissingPrices() {
        Stock stock = sampleStock();
        when(stockRepository.findTop10ByOrderBySymbolAsc()).thenReturn(List.of(stock));
        when(stockPriceRepository.findByStock_SymbolIn(List.of("AAPL"))).thenReturn(List.of());

        List<StockSummaryResponse> summaries = productService.getStockSummaries();

        assertThat(summaries).hasSize(1);
        assertThat(summaries.get(0).getLastPrice()).isNull();
    }

    @Test
    void getStockDetailReturnsDetail() {
        Stock stock = sampleStock();
        StockPrice price = samplePrice(stock);
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.of(stock));
        when(stockPriceRepository.findByStock_SymbolIgnoreCase("AAPL")).thenReturn(Optional.of(price));

        StockDetailResponse detail = productService.getStockDetail("AAPL");

        assertThat(detail.getSymbol()).isEqualTo("AAPL");
        assertThat(detail.getLastPrice()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    void getStockDetailThrowsWhenStockMissing() {
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getStockDetail("AAPL"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Stock AAPL not found");
    }

    @Test
    void getStockDetailThrowsWhenPriceMissing() {
        Stock stock = sampleStock();
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.of(stock));
        when(stockPriceRepository.findByStock_SymbolIgnoreCase("AAPL")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getStockDetail("AAPL"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Market data for AAPL not found");
    }
}
