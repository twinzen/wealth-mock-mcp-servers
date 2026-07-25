package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/market-data")
@RequiredArgsConstructor
public class MarketDataController {

    private static final int MAX_SYMBOLS = 10;

    private final MarketDataService marketDataService;

    @GetMapping
    public List<MarketDataResponse> getMarketData(@RequestParam String symbols) {
        List<String> symbolList = Arrays.stream(symbols.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .limit(MAX_SYMBOLS + 1L)
                .toList();

        if (symbolList.isEmpty()) {
            throw new IllegalArgumentException("At least one symbol must be provided");
        }
        if (symbolList.size() > MAX_SYMBOLS) {
            throw new IllegalArgumentException("A maximum of %d symbols is supported".formatted(MAX_SYMBOLS));
        }

        return marketDataService.getRealTimePrices(symbolList);
    }

    @GetMapping("/{symbol}/history")
    public List<StockPriceHistoryPointResponse> getPriceHistory(@PathVariable String symbol,
                                                                  @RequestParam(defaultValue = "90") int days) {
        return marketDataService.getPriceHistory(symbol, days);
    }
}
