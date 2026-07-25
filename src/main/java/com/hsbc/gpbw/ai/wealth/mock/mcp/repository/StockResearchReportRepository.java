package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockResearchReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockResearchReportRepository extends JpaRepository<StockResearchReport, Long> {

    Optional<StockResearchReport> findByStock_SymbolIgnoreCase(String symbol);
}
