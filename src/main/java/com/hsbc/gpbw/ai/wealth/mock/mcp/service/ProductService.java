package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;

    public List<StockSummaryResponse> getStockSummaries() {
        List<Stock> stocks = stockRepository.findTop10ByOrderBySymbolAsc();
        Map<String, StockPrice> priceBySymbol = stockPriceRepository.findByStock_SymbolIn(
                        stocks.stream().map(Stock::getSymbol).toList())
                .stream()
                .collect(Collectors.toMap(sp -> sp.getStock().getSymbol(), sp -> sp));

        return stocks.stream()
                .map(stock -> {
                    StockPrice price = priceBySymbol.get(stock.getSymbol());
                    return StockSummaryResponse.builder()
                            .symbol(stock.getSymbol())
                            .name(stock.getName())
                            .exchange(stock.getExchange())
                            .sector(stock.getSector())
                            .lastPrice(price != null ? price.getLastPrice() : null)
                            .build();
                })
                .toList();
    }

    public StockDetailResponse getStockDetail(String symbol) {
        Stock stock = stockRepository.findBySymbolIgnoreCase(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock %s not found".formatted(symbol)));

        StockPrice price = stockPriceRepository.findByStock_SymbolIgnoreCase(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Market data for %s not found".formatted(symbol)));

        return StockDetailResponse.builder()
                .symbol(stock.getSymbol())
                .name(stock.getName())
                .exchange(stock.getExchange())
                .sector(stock.getSector())
                .industry(stock.getIndustry())
                .description(stock.getDescription())
                .lastPrice(price.getLastPrice())
                .dayChange(price.getDayChange())
                .dayChangePercent(price.getDayChangePercent())
                .lastUpdated(price.getLastUpdated())
                .build();
    }
}
