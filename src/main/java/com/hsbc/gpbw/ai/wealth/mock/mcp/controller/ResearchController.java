package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ResearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/research")
@RequiredArgsConstructor
public class ResearchController {

    private final ResearchService researchService;

    @GetMapping("/{symbol}")
    public StockResearchReportResponse getResearchReport(@PathVariable String symbol) {
        return researchService.getResearchReport(symbol);
    }
}
