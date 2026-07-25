package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.MarketDataService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarketDataController.class)
@Import(RestExceptionHandler.class)
class MarketDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MarketDataService marketDataService;

    @Test
    void getMarketDataReturnsQuotes() throws Exception {
        List<MarketDataResponse> responses = List.of(
                MarketDataResponse.builder()
                        .symbol("AAPL")
                        .lastPrice(BigDecimal.TEN)
                        .dayChange(BigDecimal.ONE)
                        .dayChangePercent(BigDecimal.valueOf(1.5))
                        .lastUpdated(LocalDateTime.now())
                        .build()
        );
        Mockito.when(marketDataService.getRealTimePrices(Mockito.anyList())).thenReturn(responses);

        mockMvc.perform(get("/api/market-data")
                        .param("symbols", "aapl,msft")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"));

        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(marketDataService).getRealTimePrices(captor.capture());
        assertThat(captor.getValue()).containsExactly("aapl", "msft");
    }

    @Test
    void getMarketDataWithoutSymbolsReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/market-data")
                        .param("symbols", " ")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("At least one symbol must be provided"));
    }

    @Test
    void getMarketDataWithTooManySymbolsReturnsBadRequest() throws Exception {
        String manySymbols = String.join(",", java.util.Collections.nCopies(11, "SYM"));

        mockMvc.perform(get("/api/market-data")
                        .param("symbols", manySymbols)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A maximum of 10 symbols is supported"));
    }

    @Test
    void getPriceHistoryReturnsPoints() throws Exception {
        List<StockPriceHistoryPointResponse> history = List.of(
                StockPriceHistoryPointResponse.builder()
                        .priceDate(java.time.LocalDate.of(2026, 7, 1))
                        .open(BigDecimal.TEN)
                        .high(BigDecimal.valueOf(11))
                        .low(BigDecimal.valueOf(9))
                        .close(BigDecimal.TEN)
                        .volume(1_500_000L)
                        .build()
        );
        Mockito.when(marketDataService.getPriceHistory("AAPL", 90)).thenReturn(history);

        mockMvc.perform(get("/api/market-data/AAPL/history").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].close").value(10))
                .andExpect(jsonPath("$[0].volume").value(1_500_000));

        Mockito.verify(marketDataService).getPriceHistory("AAPL", 90);
    }

    @Test
    void getPriceHistoryWithCustomDaysDelegatesToService() throws Exception {
        Mockito.when(marketDataService.getPriceHistory("AAPL", 30)).thenReturn(List.of());

        mockMvc.perform(get("/api/market-data/AAPL/history")
                        .param("days", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        Mockito.verify(marketDataService).getPriceHistory("AAPL", 30);
    }
}
