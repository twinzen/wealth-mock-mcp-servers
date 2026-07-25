package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPriceHistory;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceHistoryRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketDataServiceTest {

    @Mock
    private StockPriceRepository stockPriceRepository;

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockPriceHistoryRepository stockPriceHistoryRepository;

    @InjectMocks
    private MarketDataService marketDataService;

    @Test
    void getRealTimePricesReturnsMappedResponses() {
        Stock stock = Stock.builder().symbol("AAPL").build();
        StockPrice price = StockPrice.builder()
                .stock(stock)
                .lastPrice(BigDecimal.TEN)
                .dayChange(BigDecimal.ONE)
                .dayChangePercent(BigDecimal.ONE)
                .lastUpdated(LocalDateTime.now())
                .build();
        when(stockPriceRepository.findByStock_SymbolIn(List.of("AAPL"))).thenReturn(List.of(price));

        List<MarketDataResponse> responses = marketDataService.getRealTimePrices(List.of("aapl"));

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void getRealTimePricesThrowsWhenMissing() {
        when(stockPriceRepository.findByStock_SymbolIn(List.of("AAPL"))).thenReturn(List.of());

        assertThatThrownBy(() -> marketDataService.getRealTimePrices(List.of("aapl")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AAPL");
    }

    @Test
    void getPriceHistoryReturnsMappedPoints() {
        Stock stock = Stock.builder().symbol("AAPL").build();
        StockPriceHistory point = StockPriceHistory.builder()
                .stock(stock)
                .priceDate(LocalDate.now())
                .openPrice(BigDecimal.TEN)
                .highPrice(BigDecimal.valueOf(11))
                .lowPrice(BigDecimal.valueOf(9))
                .closePrice(BigDecimal.TEN)
                .volume(1_000_000L)
                .build();
        when(stockRepository.existsBySymbolIgnoreCase("AAPL")).thenReturn(true);
        when(stockPriceHistoryRepository.findByStock_SymbolIgnoreCaseAndPriceDateGreaterThanEqualOrderByPriceDateAsc(
                eq("AAPL"), any(LocalDate.class))).thenReturn(List.of(point));

        List<StockPriceHistoryPointResponse> history = marketDataService.getPriceHistory("aapl", 30);

        assertThat(history).hasSize(1);
        assertThat(history.get(0).getClose()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void getPriceHistoryThrowsWhenStockUnknown() {
        when(stockRepository.existsBySymbolIgnoreCase("AAPL")).thenReturn(false);

        assertThatThrownBy(() -> marketDataService.getPriceHistory("aapl", 30))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AAPL");
    }

    @Test
    void getPriceHistoryThrowsWhenNoDataFound() {
        when(stockRepository.existsBySymbolIgnoreCase("AAPL")).thenReturn(true);
        when(stockPriceHistoryRepository.findByStock_SymbolIgnoreCaseAndPriceDateGreaterThanEqualOrderByPriceDateAsc(
                eq("AAPL"), any(LocalDate.class))).thenReturn(List.of());

        assertThatThrownBy(() -> marketDataService.getPriceHistory("aapl", 30))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPriceHistoryRejectsInvalidDays() {
        assertThatThrownBy(() -> marketDataService.getPriceHistory("aapl", 0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> marketDataService.getPriceHistory("aapl", 91))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
