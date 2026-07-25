package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.MarketDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketDataMcpToolsTest {

    @Mock
    private MarketDataService marketDataService;

    private MarketDataMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new MarketDataMcpTools(marketDataService);
    }

    @Test
    void getMarketQuotesDelegatesAndNormalizesSymbols() {
        when(marketDataService.getRealTimePrices(org.mockito.ArgumentMatchers.anyList()))
                .thenReturn(List.of(MarketDataResponse.builder().symbol("AAPL").build()));
        List<MarketDataResponse> responses = tools.getMarketQuotes("aapl, msft");

        assertThat(responses).hasSize(1);
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(marketDataService).getRealTimePrices(captor.capture());
        assertThat(captor.getValue()).containsExactly("AAPL", "MSFT");
    }

    @Test
    void getStockPriceHistoryDefaultsToNinetyDays() {
        when(marketDataService.getPriceHistory("AAPL", 90))
                .thenReturn(List.of(StockPriceHistoryPointResponse.builder().build()));

        List<StockPriceHistoryPointResponse> history = tools.getStockPriceHistory("AAPL", null);

        assertThat(history).hasSize(1);
        verify(marketDataService).getPriceHistory("AAPL", 90);
    }

    @Test
    void getStockPriceHistoryDelegatesWithProvidedDays() {
        when(marketDataService.getPriceHistory("AAPL", 30))
                .thenReturn(List.of());

        tools.getStockPriceHistory("AAPL", 30);

        verify(marketDataService).getPriceHistory("AAPL", 30);
    }
}
