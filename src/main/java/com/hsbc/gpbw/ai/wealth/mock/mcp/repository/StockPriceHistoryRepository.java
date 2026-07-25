package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StockPriceHistoryRepository extends JpaRepository<StockPriceHistory, Long> {

    List<StockPriceHistory> findByStock_SymbolIgnoreCaseAndPriceDateGreaterThanEqualOrderByPriceDateAsc(
            String symbol, LocalDate fromDate);
}
