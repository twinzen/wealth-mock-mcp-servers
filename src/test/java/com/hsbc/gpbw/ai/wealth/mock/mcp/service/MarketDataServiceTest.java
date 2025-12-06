package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketDataServiceTest {

    @Mock
    private StockPriceRepository stockPriceRepository;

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
}
