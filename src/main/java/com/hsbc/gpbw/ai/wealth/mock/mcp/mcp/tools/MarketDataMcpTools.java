package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class MarketDataMcpTools {

    private final MarketDataService marketDataService;

    @Tool(name = "get_market_quotes", description = "Retrieve real-time market quotes for up to 10 symbols.")
    public List<MarketDataResponse> getMarketQuotes(String symbolsCsv) {
        List<String> symbols = Arrays.stream(symbolsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.US))
                .limit(10)
                .toList();
        return marketDataService.getRealTimePrices(symbols);
    }

    @Tool(name = "get_stock_price_history", description = "Retrieve daily OHLCV price history for a stock over the trailing period (default 90 days, max 90 days / ~3 months).")
    public List<StockPriceHistoryPointResponse> getStockPriceHistory(String symbol, Integer days) {
        int effectiveDays = days != null ? days : 90;
        return marketDataService.getPriceHistory(symbol, effectiveDays);
    }
}
