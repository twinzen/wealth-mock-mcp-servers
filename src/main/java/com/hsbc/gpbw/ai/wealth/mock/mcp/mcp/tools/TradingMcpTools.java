package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.BuyingPowerResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.OrderResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.PlaceOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateOrderRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.TradingService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TradingMcpTools {

    private final TradingService tradingService;

    @Tool(name = "place_order", description = "Place a trading order for a customer. Provide limitPrice when type is LIMIT.")
    public OrderResponse placeOrder(String customerNumber,
                                    String symbol,
                                    OrderSide side,
                                    OrderType type,
                                    BigDecimal quantity,
                                    @Nullable BigDecimal limitPrice) {
        PlaceOrderRequest request = new PlaceOrderRequest(customerNumber, symbol, side, type, quantity, limitPrice);
        return tradingService.placeOrder(request);
    }

    @Tool(name = "update_order", description = "Update an existing order's quantity, limit price, or status.")
    public OrderResponse updateOrder(Long orderId,
                                     String customerNumber,
                                     @Nullable BigDecimal quantity,
                                     @Nullable BigDecimal limitPrice,
                                     @Nullable OrderStatus status) {
        UpdateOrderRequest request = new UpdateOrderRequest(customerNumber, quantity, limitPrice, status);
        return tradingService.updateOrder(orderId, request);
    }

    @Tool(name = "cancel_order", description = "Cancel an order with an optional reason.")
    public OrderResponse cancelOrder(Long orderId, String customerNumber, @Nullable String reason) {
        return tradingService.cancelOrder(orderId, new com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CancelOrderRequest(customerNumber, reason));
    }

    @Tool(name = "list_customer_orders", description = "List recent orders for a customer ordered by recency.")
    public List<OrderResponse> listCustomerOrders(String customerNumber) {
        return tradingService.getOrdersForCustomer(customerNumber);
    }

    @Tool(name = "get_buying_power", description = "Retrieve current buying power for a customer.")
    public BuyingPowerResponse getBuyingPower(String customerNumber) {
        return tradingService.getBuyingPower(customerNumber);
    }
}
