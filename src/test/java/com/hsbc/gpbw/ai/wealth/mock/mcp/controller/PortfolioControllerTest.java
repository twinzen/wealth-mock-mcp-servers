package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.HoldingResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.PortfolioService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PortfolioController.class)
@Import(RestExceptionHandler.class)
class PortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PortfolioService portfolioService;

    @Test
    void getHoldingsReturnsPortfolio() throws Exception {
        List<HoldingResponse> holdings = List.of(
                HoldingResponse.builder()
                        .symbol("AAPL")
                        .name("Apple")
                        .quantity(BigDecimal.ONE)
                        .averagePrice(BigDecimal.TEN)
                        .marketPrice(BigDecimal.valueOf(11))
                        .marketValue(BigDecimal.valueOf(11))
                        .unrealizedGain(BigDecimal.ONE)
                        .build()
        );
        Mockito.when(portfolioService.getHoldings("CUST-1")).thenReturn(holdings);

        mockMvc.perform(get("/api/portfolio/CUST-1/holdings").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("AAPL"));

        verify(portfolioService).getHoldings("CUST-1");
    }
}
