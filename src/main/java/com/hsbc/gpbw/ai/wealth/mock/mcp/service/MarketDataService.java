package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.MarketDataResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MarketDataService {

    private final StockPriceRepository stockPriceRepository;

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
}
