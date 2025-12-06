package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.BuyingPowerResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CancelOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.OrderResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.PlaceOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.TradingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradingMcpToolsTest {

    @Mock
    private TradingService tradingService;

    private TradingMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new TradingMcpTools(tradingService);
    }

    @Test
    void placeOrderDelegatesToService() {
        OrderResponse response = OrderResponse.builder().id(1L).customerNumber("CUST-1").symbol("AAPL").build();
        when(tradingService.placeOrder(org.mockito.ArgumentMatchers.any(PlaceOrderRequest.class))).thenReturn(response);

        OrderResponse result = tools.placeOrder("CUST-1", "AAPL", OrderSide.BUY, OrderType.MARKET, BigDecimal.ONE, null);

        assertThat(result).isEqualTo(response);
        ArgumentCaptor<PlaceOrderRequest> captor = ArgumentCaptor.forClass(PlaceOrderRequest.class);
        verify(tradingService).placeOrder(captor.capture());
        assertThat(captor.getValue().getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void updateOrderDelegates() {
        OrderResponse response = OrderResponse.builder().build();
        when(tradingService.updateOrder(org.mockito.ArgumentMatchers.eq(5L), org.mockito.ArgumentMatchers.any(UpdateOrderRequest.class)))
                .thenReturn(response);

        OrderResponse result = tools.updateOrder(5L, "CUST-1", BigDecimal.TEN, null, OrderStatus.PENDING);

        assertThat(result).isEqualTo(response);
        verify(tradingService).updateOrder(org.mockito.ArgumentMatchers.eq(5L), org.mockito.ArgumentMatchers.any(UpdateOrderRequest.class));
    }

    @Test
    void cancelOrderDelegates() {
        OrderResponse response = OrderResponse.builder().status(OrderStatus.CANCELLED).build();
        when(tradingService.cancelOrder(org.mockito.ArgumentMatchers.eq(9L), org.mockito.ArgumentMatchers.any(CancelOrderRequest.class)))
                .thenReturn(response);

        OrderResponse result = tools.cancelOrder(9L, "CUST-1", "reason");

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        verify(tradingService).cancelOrder(org.mockito.ArgumentMatchers.eq(9L), org.mockito.ArgumentMatchers.any(CancelOrderRequest.class));
    }

    @Test
    void listCustomerOrdersDelegates() {
        when(tradingService.getOrdersForCustomer("CUST-1")).thenReturn(List.of());
        tools.listCustomerOrders("CUST-1");
        verify(tradingService).getOrdersForCustomer("CUST-1");
    }

    @Test
    void getBuyingPowerDelegates() {
        when(tradingService.getBuyingPower("CUST-1")).thenReturn(BuyingPowerResponse.builder().customerNumber("CUST-1").build());
        tools.getBuyingPower("CUST-1");
        verify(tradingService).getBuyingPower("CUST-1");
    }
}
