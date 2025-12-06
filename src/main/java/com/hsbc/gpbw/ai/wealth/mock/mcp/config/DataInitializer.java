package com.hsbc.gpbw.ai.wealth.mock.mcp.config;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.FinancialPlanningQuestionnaire;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Holding;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Order;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.FinancialPlanningQuestionnaireRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.HoldingRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.OrderRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final CustomerRepository customerRepository;
    private final HoldingRepository holdingRepository;
    private final OrderRepository orderRepository;
    private final FinancialPlanningQuestionnaireRepository questionnaireRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (stockRepository.count() > 0) {
            return;
        }

        List<Stock> stocks = stockRepository.saveAll(List.of(
                Stock.builder().symbol("AAPL").name("Apple Inc.").exchange("NASDAQ").sector("Technology").industry("Consumer Electronics").description("Apple designs, manufactures and markets smartphones, personal computers, tablets, wearables and accessories.").build(),
                Stock.builder().symbol("MSFT").name("Microsoft Corporation").exchange("NASDAQ").sector("Technology").industry("Software").description("Microsoft develops, licenses, and supports software, services, devices, and solutions worldwide.").build(),
                Stock.builder().symbol("GOOGL").name("Alphabet Inc. Class A").exchange("NASDAQ").sector("Communication Services").industry("Internet Content & Information").description("Alphabet provides online advertising services in the United States and internationally.").build(),
                Stock.builder().symbol("AMZN").name("Amazon.com, Inc.").exchange("NASDAQ").sector("Consumer Discretionary").industry("Internet Retail").description("Amazon engages in the retail sale of consumer products and subscriptions in North America and internationally.").build(),
                Stock.builder().symbol("TSLA").name("Tesla, Inc.").exchange("NASDAQ").sector("Consumer Discretionary").industry("Auto Manufacturers").description("Tesla designs, develops, manufactures, leases, and sells electric vehicles, energy generation, and storage systems.").build(),
                Stock.builder().symbol("JPM").name("JPMorgan Chase & Co.").exchange("NYSE").sector("Financials").industry("Banks - Diversified").description("JPMorgan Chase provides financial services worldwide.").build(),
                Stock.builder().symbol("V").name("Visa Inc.").exchange("NYSE").sector("Financials").industry("Credit Services").description("Visa facilitates electronic funds transfers throughout the world.").build(),
                Stock.builder().symbol("NFLX").name("Netflix, Inc.").exchange("NASDAQ").sector("Communication Services").industry("Entertainment").description("Netflix offers entertainment services by streaming TV series, documentaries, feature films, and mobile games.").build(),
                Stock.builder().symbol("NVDA").name("NVIDIA Corporation").exchange("NASDAQ").sector("Technology").industry("Semiconductors").description("NVIDIA provides graphics, compute and networking solutions.").build(),
                Stock.builder().symbol("BAC").name("Bank of America Corporation").exchange("NYSE").sector("Financials").industry("Banks - Diversified").description("Bank of America provides banking and financial products and services.").build()
        ));

        stocks.forEach(stock -> stockPriceRepository.save(
                StockPrice.builder()
                        .stock(stock)
                        .lastPrice(generatePrice(stock.getSymbol()))
                        .dayChange(new BigDecimal("1.25"))
                        .dayChangePercent(new BigDecimal("0.85"))
                        .lastUpdated(LocalDateTime.now())
                        .build()
        ));

        List<Customer> customers = customerRepository.saveAll(List.of(
                Customer.builder().customerNumber("CUST-001").fullName("Lara Smith").email("lara.smith@example.com").buyingPower(new BigDecimal("250000")).build(),
                Customer.builder().customerNumber("CUST-002").fullName("Daniel Craig").email("daniel.craig@example.com").buyingPower(new BigDecimal("125000")).build(),
                Customer.builder().customerNumber("CUST-003").fullName("Alex Johnson").email("alex.johnson@example.com").buyingPower(new BigDecimal("50000")).build()
        ));

        holdingRepository.saveAll(List.of(
                Holding.builder().customer(customers.get(0)).stock(stocks.get(0)).quantity(new BigDecimal("120")).averagePrice(new BigDecimal("145.25")).build(),
                Holding.builder().customer(customers.get(0)).stock(stocks.get(4)).quantity(new BigDecimal("40")).averagePrice(new BigDecimal("650.00")).build(),
                Holding.builder().customer(customers.get(1)).stock(stocks.get(2)).quantity(new BigDecimal("25")).averagePrice(new BigDecimal("2100.00")).build(),
                Holding.builder().customer(customers.get(2)).stock(stocks.get(9)).quantity(new BigDecimal("300")).averagePrice(new BigDecimal("32.50")).build()
        ));

        orderRepository.saveAll(List.of(
                Order.builder().customer(customers.get(0)).stock(stocks.get(0)).side(OrderSide.BUY).type(OrderType.LIMIT).quantity(new BigDecimal("50")).filledQuantity(new BigDecimal("20")).limitPrice(new BigDecimal("150.00")).status(OrderStatus.PARTIALLY_FILLED).createdAt(LocalDateTime.now().minusDays(2)).updatedAt(LocalDateTime.now().minusDays(1)).build(),
                Order.builder().customer(customers.get(0)).stock(stocks.get(1)).side(OrderSide.SELL).type(OrderType.MARKET).quantity(new BigDecimal("10")).filledQuantity(new BigDecimal("10")).status(OrderStatus.FILLED).createdAt(LocalDateTime.now().minusDays(5)).updatedAt(LocalDateTime.now().minusDays(5)).build(),
                Order.builder().customer(customers.get(1)).stock(stocks.get(2)).side(OrderSide.BUY).type(OrderType.MARKET).quantity(new BigDecimal("5")).filledQuantity(new BigDecimal("5")).status(OrderStatus.FILLED).createdAt(LocalDateTime.now().minusDays(1)).updatedAt(LocalDateTime.now()).build()
        ));

        questionnaireRepository.saveAll(customers.stream()
                .map(customer -> FinancialPlanningQuestionnaire.builder()
                        .customer(customer)
                        .questionnaireId(UUID.randomUUID().toString())
                        .title("Standard Financial Planning Questionnaire")
                        .riskProfile("Moderate")
                        .questionnaireData("{\"goals\":[\"Retirement\",\"Education\"],\"investmentHorizon\":\"10+ years\",\"notes\":\"Initial profile\"}")
                        .createdAt(LocalDateTime.now().minusDays(7))
                        .updatedAt(LocalDateTime.now().minusDays(2))
                        .build())
                .toList());
    }

    private BigDecimal generatePrice(String symbol) {
        return switch (symbol) {
            case "AAPL" -> new BigDecimal("189.57");
            case "MSFT" -> new BigDecimal("425.12");
            case "GOOGL" -> new BigDecimal("173.45");
            case "AMZN" -> new BigDecimal("187.65");
            case "TSLA" -> new BigDecimal("245.76");
            case "JPM" -> new BigDecimal("196.11");
            case "V" -> new BigDecimal("284.32");
            case "NFLX" -> new BigDecimal("610.45");
            case "NVDA" -> new BigDecimal("987.32");
            case "BAC" -> new BigDecimal("38.92");
            default -> new BigDecimal("100.00");
        };
    }
}
