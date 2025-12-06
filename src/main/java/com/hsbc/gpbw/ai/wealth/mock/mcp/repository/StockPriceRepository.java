package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    Optional<StockPrice> findByStock_SymbolIgnoreCase(String symbol);

    List<StockPrice> findByStock_SymbolIn(List<String> symbols);
}
