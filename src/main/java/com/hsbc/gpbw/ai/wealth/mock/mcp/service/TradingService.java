package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Order;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TradingService {

    private final CustomerRepository customerRepository;
    private final StockRepository stockRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Customer customer = findCustomer(request.getCustomerNumber());
        Stock stock = findStock(request.getSymbol());

        if (request.getType() == OrderType.LIMIT && request.getLimitPrice() == null) {
            throw new BusinessRuleException("Limit price is required for LIMIT orders");
        }

        Order order = Order.builder()
                .customer(customer)
                .stock(stock)
                .side(request.getSide())
                .type(request.getType())
                .quantity(request.getQuantity())
                .filledQuantity(BigDecimal.ZERO)
                .limitPrice(request.getType() == OrderType.LIMIT ? request.getLimitPrice() : null)
                .status(OrderStatus.NEW)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        Order order = orderRepository.findByIdAndCustomer_CustomerNumber(orderId, request.getCustomerNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Order %d not found for customer %s".formatted(orderId, request.getCustomerNumber())));

        if (isTerminal(order.getStatus())) {
            throw new BusinessRuleException("Cannot update an order in status " + order.getStatus());
        }

        if (request.getQuantity() != null) {
            order.setQuantity(request.getQuantity());
        }

        if (request.getLimitPrice() != null) {
            if (order.getType() != OrderType.LIMIT) {
                throw new BusinessRuleException("Only LIMIT orders have a limit price");
            }
            order.setLimitPrice(request.getLimitPrice());
        }

        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }

        order.setUpdatedAt(LocalDateTime.now());
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, CancelOrderRequest request) {
        Order order = orderRepository.findByIdAndCustomer_CustomerNumber(orderId, request.getCustomerNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Order %d not found for customer %s".formatted(orderId, request.getCustomerNumber())));

        if (isTerminal(order.getStatus())) {
            throw new BusinessRuleException("Order is already in terminal status " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForCustomer(String customerNumber) {
        findCustomer(customerNumber);
        return orderRepository.findByCustomer_CustomerNumberOrderByCreatedAtDesc(customerNumber)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BuyingPowerResponse getBuyingPower(String customerNumber) {
        Customer customer = findCustomer(customerNumber);
        return BuyingPowerResponse.builder()
                .customerNumber(customer.getCustomerNumber())
                .buyingPower(customer.getBuyingPower())
                .build();
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerNumber(order.getCustomer().getCustomerNumber())
                .symbol(order.getStock().getSymbol())
                .side(order.getSide())
                .type(order.getType())
                .status(order.getStatus())
                .quantity(order.getQuantity())
                .filledQuantity(order.getFilledQuantity())
                .limitPrice(order.getLimitPrice())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private Customer findCustomer(String customerNumber) {
        return customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer %s not found".formatted(customerNumber)));
    }

    private Stock findStock(String symbol) {
        return stockRepository.findBySymbolIgnoreCase(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock %s not found".formatted(symbol)));
    }

    private boolean isTerminal(OrderStatus status) {
        return status == OrderStatus.CANCELLED || status == OrderStatus.FILLED || status == OrderStatus.REJECTED;
    }
}
