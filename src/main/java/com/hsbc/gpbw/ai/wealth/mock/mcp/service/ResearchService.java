package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockResearchReport;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockResearchReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResearchService {

    private final StockResearchReportRepository stockResearchReportRepository;

    public StockResearchReportResponse getResearchReport(String symbol) {
        StockResearchReport report = stockResearchReportRepository.findByStock_SymbolIgnoreCase(symbol)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Research report for %s not found".formatted(symbol.toUpperCase())));

        return StockResearchReportResponse.builder()
                .symbol(report.getStock().getSymbol())
                .companyName(report.getStock().getName())
                .analystFirm(report.getAnalystFirm())
                .rating(report.getRating().name())
                .targetPrice(report.getTargetPrice())
                .reportDate(report.getReportDate())
                .summary(report.getSummary())
                .marketCap(report.getMarketCap())
                .peRatio(report.getPeRatio())
                .epsTtm(report.getEpsTtm())
                .dividendYieldPercent(report.getDividendYieldPercent())
                .weekHigh52(report.getWeekHigh52())
                .weekLow52(report.getWeekLow52())
                .build();
    }
}
