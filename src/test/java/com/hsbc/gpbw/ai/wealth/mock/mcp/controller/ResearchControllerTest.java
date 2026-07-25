package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ResearchService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResearchController.class)
@Import(RestExceptionHandler.class)
class ResearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ResearchService researchService;

    @Test
    void getResearchReportReturnsReport() throws Exception {
        StockResearchReportResponse response = StockResearchReportResponse.builder()
                .symbol("AAPL")
                .companyName("Apple Inc.")
                .analystFirm("Goldman Sachs")
                .rating("BUY")
                .targetPrice(new BigDecimal("220.00"))
                .reportDate(LocalDate.of(2026, 7, 22))
                .summary("Bullish outlook.")
                .marketCap(new BigDecimal("2950000000000"))
                .peRatio(new BigDecimal("31.50"))
                .epsTtm(new BigDecimal("6.02"))
                .dividendYieldPercent(new BigDecimal("0.45"))
                .weekHigh52(new BigDecimal("199.6200"))
                .weekLow52(new BigDecimal("164.0800"))
                .build();
        Mockito.when(researchService.getResearchReport("AAPL")).thenReturn(response);

        mockMvc.perform(get("/api/research/AAPL").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("AAPL"))
                .andExpect(jsonPath("$.rating").value("BUY"))
                .andExpect(jsonPath("$.targetPrice").value(220.00));

        Mockito.verify(researchService).getResearchReport(eq("AAPL"));
    }

    @Test
    void getResearchReportReturnsNotFound() throws Exception {
        Mockito.when(researchService.getResearchReport("ZZZZ"))
                .thenThrow(new ResourceNotFoundException("Research report for ZZZZ not found"));

        mockMvc.perform(get("/api/research/ZZZZ").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Research report for ZZZZ not found"));
    }
}
