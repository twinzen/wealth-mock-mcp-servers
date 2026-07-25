package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.RecommendationRating;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockResearchReport;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockResearchReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResearchServiceTest {

    @Mock
    private StockResearchReportRepository stockResearchReportRepository;

    @InjectMocks
    private ResearchService researchService;

    @Test
    void getResearchReportReturnsMappedResponse() {
        Stock stock = Stock.builder().symbol("AAPL").name("Apple Inc.").build();
        StockResearchReport report = StockResearchReport.builder()
                .stock(stock)
                .analystFirm("Goldman Sachs")
                .rating(RecommendationRating.BUY)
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
        when(stockResearchReportRepository.findByStock_SymbolIgnoreCase("aapl")).thenReturn(Optional.of(report));

        StockResearchReportResponse response = researchService.getResearchReport("aapl");

        assertThat(response.getSymbol()).isEqualTo("AAPL");
        assertThat(response.getCompanyName()).isEqualTo("Apple Inc.");
        assertThat(response.getRating()).isEqualTo("BUY");
        assertThat(response.getTargetPrice()).isEqualTo(new BigDecimal("220.00"));
    }

    @Test
    void getResearchReportThrowsWhenMissing() {
        when(stockResearchReportRepository.findByStock_SymbolIgnoreCase("aapl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> researchService.getResearchReport("aapl"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AAPL");
    }
}
