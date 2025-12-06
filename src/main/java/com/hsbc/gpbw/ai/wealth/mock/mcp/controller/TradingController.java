package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.BuyingPowerResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CancelOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.OrderResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.PlaceOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.TradingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TradingController {

    private final TradingService tradingService;

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return tradingService.placeOrder(request);
    }

    @PutMapping("/orders/{orderId}")
    public OrderResponse updateOrder(@PathVariable Long orderId, @Valid @RequestBody UpdateOrderRequest request) {
        return tradingService.updateOrder(orderId, request);
    }

    @PostMapping("/orders/{orderId}/cancel")
    public OrderResponse cancelOrder(@PathVariable Long orderId, @Valid @RequestBody CancelOrderRequest request) {
        return tradingService.cancelOrder(orderId, request);
    }

    @GetMapping("/orders/customer/{customerNumber}")
    public List<OrderResponse> getCustomerOrders(@PathVariable String customerNumber) {
        return tradingService.getOrdersForCustomer(customerNumber);
    }

    @GetMapping("/customers/{customerNumber}/buying-power")
    public BuyingPowerResponse getBuyingPower(@PathVariable String customerNumber) {
        return tradingService.getBuyingPower(customerNumber);
    }
}
