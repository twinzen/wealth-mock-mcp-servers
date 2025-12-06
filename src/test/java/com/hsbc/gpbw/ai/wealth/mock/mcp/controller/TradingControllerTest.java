package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.BuyingPowerResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.OrderResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.TradingService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TradingController.class)
@Import(RestExceptionHandler.class)
class TradingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TradingService tradingService;

    private OrderResponse sampleOrderResponse() {
        return OrderResponse.builder()
                .id(10L)
                .customerNumber("CUST-1")
                .symbol("AAPL")
                .side(OrderSide.BUY)
                .type(OrderType.MARKET)
                .status(OrderStatus.NEW)
                .quantity(BigDecimal.TEN)
                .filledQuantity(BigDecimal.ZERO)
                .limitPrice(null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void placeOrderCreatesOrder() throws Exception {
        Mockito.when(tradingService.placeOrder(any())).thenReturn(sampleOrderResponse());

        String body = """
                {
                  "customerNumber": "CUST-1",
                  "symbol": "AAPL",
                  "side": "BUY",
                  "type": "MARKET",
                  "quantity": 5
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("AAPL"));

        verify(tradingService).placeOrder(any());
    }

    @Test
    void updateOrderMutatesOrder() throws Exception {
        Mockito.when(tradingService.updateOrder(eq(55L), any())).thenReturn(sampleOrderResponse());

        String body = """
                {
                  "customerNumber": "CUST-1",
                  "quantity": 7,
                  "status": "PENDING"
                }
                """;

        mockMvc.perform(put("/api/orders/55")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));

        verify(tradingService).updateOrder(eq(55L), any());
    }

    @Test
    void cancelOrderCancels() throws Exception {
        Mockito.when(tradingService.cancelOrder(eq(77L), any())).thenReturn(sampleOrderResponse());

        String body = """
                {
                  "customerNumber": "CUST-1",
                  "reason": "test"
                }
                """;

        mockMvc.perform(post("/api/orders/77/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"));

        verify(tradingService).cancelOrder(eq(77L), any());
    }

    @Test
    void getCustomerOrdersReturnsList() throws Exception {
        Mockito.when(tradingService.getOrdersForCustomer("CUST-1"))
                .thenReturn(List.of(sampleOrderResponse()));

        mockMvc.perform(get("/api/orders/customer/CUST-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerNumber").value("CUST-1"));

        verify(tradingService).getOrdersForCustomer("CUST-1");
    }

    @Test
    void getBuyingPowerReturnsValue() throws Exception {
        BuyingPowerResponse response = BuyingPowerResponse.builder()
                .customerNumber("CUST-1")
                .buyingPower(BigDecimal.valueOf(1000))
                .build();
        Mockito.when(tradingService.getBuyingPower("CUST-1")).thenReturn(response);

        mockMvc.perform(get("/api/customers/CUST-1/buying-power"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buyingPower").value(1000));

        verify(tradingService).getBuyingPower("CUST-1");
    }
}
