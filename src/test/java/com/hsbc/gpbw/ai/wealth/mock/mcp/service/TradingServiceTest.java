package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Order;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.BuyingPowerResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CancelOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.OrderResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.PlaceOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.BusinessRuleException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.OrderRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradingServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private StockRepository stockRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private TradingService tradingService;

    private Customer customer;
    private Stock stock;

    @BeforeEach
    void setUp() {
        customer = Customer.builder().id(1L).customerNumber("CUST-1").buyingPower(BigDecimal.valueOf(1000)).build();
        stock = Stock.builder().id(2L).symbol("AAPL").name("Apple").build();
    }

    private Order existingOrder(OrderStatus status, OrderType type) {
        return Order.builder()
                .id(10L)
                .customer(customer)
                .stock(stock)
                .side(OrderSide.BUY)
                .type(type)
                .quantity(BigDecimal.TEN)
                .filledQuantity(BigDecimal.ZERO)
                .limitPrice(BigDecimal.valueOf(100))
                .status(status)
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusHours(1))
                .build();
    }

    @Test
    void placeOrderCreatesOrder() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.of(stock));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order argument = invocation.getArgument(0);
            argument.setId(99L);
            return argument;
        });

        PlaceOrderRequest request = new PlaceOrderRequest("CUST-1", "AAPL", OrderSide.BUY, OrderType.MARKET, BigDecimal.TEN, null);
        OrderResponse response = tradingService.placeOrder(request);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getCustomerNumber()).isEqualTo("CUST-1");
    }

    @Test
    void placeOrderValidatesLimitPrice() {
        PlaceOrderRequest request = new PlaceOrderRequest("CUST-1", "AAPL", OrderSide.BUY, OrderType.LIMIT, BigDecimal.ONE, null);
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.of(stock));

        assertThatThrownBy(() -> tradingService.placeOrder(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Limit price is required");
    }

    @Test
    void updateOrderMutatesFields() {
        Order order = existingOrder(OrderStatus.NEW, OrderType.LIMIT);
        when(orderRepository.findByIdAndCustomer_CustomerNumber(10L, "CUST-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateOrderRequest request = new UpdateOrderRequest("CUST-1", BigDecimal.valueOf(5), BigDecimal.valueOf(120), OrderStatus.PENDING);
        OrderResponse response = tradingService.updateOrder(10L, request);

        assertThat(response.getQuantity()).isEqualByComparingTo(BigDecimal.valueOf(5));
        assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void updateOrderRejectsTerminalStatus() {
        Order order = existingOrder(OrderStatus.CANCELLED, OrderType.MARKET);
        when(orderRepository.findByIdAndCustomer_CustomerNumber(10L, "CUST-1")).thenReturn(Optional.of(order));

        UpdateOrderRequest request = new UpdateOrderRequest("CUST-1", null, null, null);
        assertThatThrownBy(() -> tradingService.updateOrder(10L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Cannot update");
    }

    @Test
    void updateOrderRejectsLimitPriceForMarketOrders() {
        Order order = existingOrder(OrderStatus.NEW, OrderType.MARKET);
        when(orderRepository.findByIdAndCustomer_CustomerNumber(10L, "CUST-1")).thenReturn(Optional.of(order));

        UpdateOrderRequest request = new UpdateOrderRequest("CUST-1", null, BigDecimal.TEN, null);
        assertThatThrownBy(() -> tradingService.updateOrder(10L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Only LIMIT orders");
    }

    @Test
    void cancelOrderSetsStatus() {
        Order order = existingOrder(OrderStatus.NEW, OrderType.MARKET);
        when(orderRepository.findByIdAndCustomer_CustomerNumber(10L, "CUST-1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CancelOrderRequest request = new CancelOrderRequest("CUST-1", "because");
        OrderResponse response = tradingService.cancelOrder(10L, request);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void cancelOrderRejectsTerminalStatus() {
        Order order = existingOrder(OrderStatus.FILLED, OrderType.MARKET);
        when(orderRepository.findByIdAndCustomer_CustomerNumber(10L, "CUST-1")).thenReturn(Optional.of(order));

        CancelOrderRequest request = new CancelOrderRequest("CUST-1", "because");
        assertThatThrownBy(() -> tradingService.cancelOrder(10L, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("terminal status");
    }

    @Test
    void getOrdersForCustomerReturnsResponses() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(orderRepository.findByCustomer_CustomerNumberOrderByCreatedAtDesc("CUST-1"))
                .thenReturn(List.of(existingOrder(OrderStatus.NEW, OrderType.MARKET)));

        List<OrderResponse> responses = tradingService.getOrdersForCustomer("CUST-1");

        assertThat(responses).hasSize(1);
        verify(orderRepository).findByCustomer_CustomerNumberOrderByCreatedAtDesc("CUST-1");
    }

    @Test
    void getBuyingPowerReturnsCustomer() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));

        BuyingPowerResponse response = tradingService.getBuyingPower("CUST-1");

        assertThat(response.getBuyingPower()).isEqualByComparingTo(BigDecimal.valueOf(1000));
    }

    @Test
    void findStockThrowsWhenMissing() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(stockRepository.findBySymbolIgnoreCase("AAPL")).thenReturn(Optional.empty());

        PlaceOrderRequest request = new PlaceOrderRequest("CUST-1", "AAPL", OrderSide.BUY, OrderType.MARKET, BigDecimal.ONE, null);
        assertThatThrownBy(() -> tradingService.placeOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Stock AAPL not found");
    }
}
