package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockPriceHistoryPointResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceHistoryRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MarketDataService {

    public static final int MAX_HISTORY_DAYS = 90;

    private final StockPriceRepository stockPriceRepository;
    private final StockRepository stockRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;

    public List<MarketDataResponse> getRealTimePrices(List<String> symbols) {
        List<String> normalized = symbols.stream()
                .map(symbol -> symbol.toUpperCase(Locale.US))
                .toList();

        var prices = stockPriceRepository.findByStock_SymbolIn(normalized);
        if (prices.isEmpty()) {
            throw new ResourceNotFoundException("No market data available for symbols " + normalized);
        }

        return prices.stream()
                .map(price -> MarketDataResponse.builder()
                        .symbol(price.getStock().getSymbol())
                        .lastPrice(price.getLastPrice())
                        .dayChange(price.getDayChange())
                        .dayChangePercent(price.getDayChangePercent())
                        .lastUpdated(price.getLastUpdated())
                        .build())
                .toList();
    }

    public List<StockPriceHistoryPointResponse> getPriceHistory(String symbol, int days) {
        String normalized = symbol.toUpperCase(Locale.US);
        if (days < 1 || days > MAX_HISTORY_DAYS) {
            throw new IllegalArgumentException(
                    "days must be between 1 and %d".formatted(MAX_HISTORY_DAYS));
        }
        if (!stockRepository.existsBySymbolIgnoreCase(normalized)) {
            throw new ResourceNotFoundException("Stock %s not found".formatted(normalized));
        }

        LocalDate fromDate = LocalDate.now().minusDays(days - 1L);
        List<StockPriceHistoryPointResponse> history = stockPriceHistoryRepository
                .findByStock_SymbolIgnoreCaseAndPriceDateGreaterThanEqualOrderByPriceDateAsc(normalized, fromDate)
                .stream()
                .map(point -> StockPriceHistoryPointResponse.builder()
                        .priceDate(point.getPriceDate())
                        .open(point.getOpenPrice())
                        .high(point.getHighPrice())
                        .low(point.getLowPrice())
                        .close(point.getClosePrice())
                        .volume(point.getVolume())
                        .build())
                .toList();

        if (history.isEmpty()) {
            throw new ResourceNotFoundException("No price history available for symbol " + normalized);
        }

        return history;
    }
}
