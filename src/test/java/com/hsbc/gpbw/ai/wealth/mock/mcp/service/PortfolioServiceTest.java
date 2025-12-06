package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Holding;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.HoldingResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.HoldingRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private HoldingRepository holdingRepository;

    @Mock
    private StockPriceRepository stockPriceRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    @Test
    void getHoldingsReturnsResponses() {
        when(customerRepository.findByCustomerNumber("CUST-1"))
                .thenReturn(Optional.of(Customer.builder().customerNumber("CUST-1").build()));
        Stock stock = Stock.builder().symbol("AAPL").name("Apple").build();
        Holding holding = Holding.builder()
                .stock(stock)
                .quantity(BigDecimal.valueOf(5))
                .averagePrice(BigDecimal.valueOf(100))
                .build();
        when(holdingRepository.findByCustomer_CustomerNumber("CUST-1")).thenReturn(List.of(holding));
        StockPrice price = StockPrice.builder()
                .stock(stock)
                .lastPrice(BigDecimal.valueOf(110))
                .build();
        when(stockPriceRepository.findByStock_SymbolIn(List.of("AAPL"))).thenReturn(List.of(price));

        List<HoldingResponse> responses = portfolioService.getHoldings("CUST-1");

        assertThat(responses).hasSize(1);
        HoldingResponse response = responses.get(0);
        assertThat(response.getMarketPrice()).isEqualByComparingTo(BigDecimal.valueOf(110));
        assertThat(response.getUnrealizedGain()).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    void getHoldingsThrowsWhenCustomerMissing() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> portfolioService.getHoldings("CUST-1"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer CUST-1 not found");
    }
}
