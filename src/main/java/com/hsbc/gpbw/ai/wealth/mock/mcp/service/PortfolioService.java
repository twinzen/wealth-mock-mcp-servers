package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Holding;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.HoldingResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.HoldingRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final CustomerRepository customerRepository;
    private final HoldingRepository holdingRepository;
    private final StockPriceRepository stockPriceRepository;

    @Transactional(readOnly = true)
    public List<HoldingResponse> getHoldings(String customerNumber) {
        customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer %s not found".formatted(customerNumber)));

        List<Holding> holdings = holdingRepository.findByCustomer_CustomerNumber(customerNumber);
        Map<String, StockPrice> priceMap = stockPriceRepository.findByStock_SymbolIn(
                        holdings.stream().map(holding -> holding.getStock().getSymbol()).toList())
                .stream()
                .collect(java.util.stream.Collectors.toMap(sp -> sp.getStock().getSymbol(), sp -> sp));

        return holdings.stream()
                .map(holding -> {
                    StockPrice price = priceMap.get(holding.getStock().getSymbol());
                    BigDecimal marketPrice = price != null ? price.getLastPrice() : BigDecimal.ZERO;
                    BigDecimal marketValue = marketPrice.multiply(holding.getQuantity()).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal costBasis = holding.getAveragePrice().multiply(holding.getQuantity()).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal unrealizedGain = marketValue.subtract(costBasis).setScale(2, RoundingMode.HALF_UP);

                    return HoldingResponse.builder()
                            .symbol(holding.getStock().getSymbol())
                            .name(holding.getStock().getName())
                            .quantity(holding.getQuantity())
                            .averagePrice(holding.getAveragePrice())
                            .marketPrice(marketPrice)
                            .marketValue(marketValue)
                            .unrealizedGain(unrealizedGain)
                            .build();
                })
                .toList();
    }
}
