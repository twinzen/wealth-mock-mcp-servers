package com.hsbc.gpbw.ai.wealth.mock.mcp.config;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.FinancialPlanningQuestionnaire;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Holding;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Order;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderSide;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderStatus;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.OrderType;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.RecommendationRating;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Stock;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPrice;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockPriceHistory;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.StockResearchReport;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.FinancialPlanningQuestionnaireRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.HoldingRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.OrderRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceHistoryRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockPriceRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.StockResearchReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int PRICE_HISTORY_DAYS = 90;

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;
    private final StockResearchReportRepository stockResearchReportRepository;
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

        stocks.forEach(stock ->
                stockPriceHistoryRepository.saveAll(generatePriceHistory(stock, generatePrice(stock.getSymbol()))));

        stocks.forEach(stock ->
                stockResearchReportRepository.save(generateResearchReport(stock, generatePrice(stock.getSymbol()))));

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

    private List<StockPriceHistory> generatePriceHistory(Stock stock, BigDecimal currentPrice) {
        Random random = new Random(stock.getSymbol().hashCode());
        double[] closes = new double[PRICE_HISTORY_DAYS];
        closes[PRICE_HISTORY_DAYS - 1] = currentPrice.doubleValue();
        for (int i = PRICE_HISTORY_DAYS - 2; i >= 0; i--) {
            double dailyReturn = (random.nextDouble() - 0.5) * 0.04;
            closes[i] = closes[i + 1] / (1 + dailyReturn);
        }

        LocalDate startDate = LocalDate.now().minusDays(PRICE_HISTORY_DAYS - 1L);
        List<StockPriceHistory> history = new ArrayList<>();
        for (int i = 0; i < PRICE_HISTORY_DAYS; i++) {
            double close = closes[i];
            double open = i == 0 ? close * (1 - (random.nextDouble() - 0.5) * 0.01) : closes[i - 1];
            double high = Math.max(open, close) * (1 + random.nextDouble() * 0.01);
            double low = Math.min(open, close) * (1 - random.nextDouble() * 0.01);
            long volume = 1_000_000L + random.nextInt(9_000_000);

            history.add(StockPriceHistory.builder()
                    .stock(stock)
                    .priceDate(startDate.plusDays(i))
                    .openPrice(toPriceScale(open))
                    .highPrice(toPriceScale(high))
                    .lowPrice(toPriceScale(low))
                    .closePrice(toPriceScale(close))
                    .volume(volume)
                    .build());
        }
        return history;
    }

    private BigDecimal toPriceScale(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }

    private StockResearchReport generateResearchReport(Stock stock, BigDecimal currentPrice) {
        LocalDate reportDate = LocalDate.now().minusDays(3);
        return switch (stock.getSymbol()) {
            case "AAPL" -> StockResearchReport.builder().stock(stock).analystFirm("Goldman Sachs")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("220.00")).reportDate(reportDate)
                    .summary("Apple's services segment continues to grow double-digits and offsets slowing hardware upgrade cycles. The upcoming iPhone refresh and expanding installed base support durable earnings growth, though China demand and regulatory scrutiny of the App Store remain key risks.")
                    .marketCap(new BigDecimal("2950000000000")).peRatio(new BigDecimal("31.50")).epsTtm(new BigDecimal("6.02"))
                    .dividendYieldPercent(new BigDecimal("0.45")).weekHigh52(new BigDecimal("199.6200")).weekLow52(new BigDecimal("164.0800")).build();
            case "MSFT" -> StockResearchReport.builder().stock(stock).analystFirm("Morgan Stanley")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("470.00")).reportDate(reportDate)
                    .summary("Azure's growth reacceleration and enterprise adoption of Copilot AI features underpin our bullish stance. Commercial bookings remain robust, though capex intensity to build out AI infrastructure will pressure near-term free cash flow margins.")
                    .marketCap(new BigDecimal("3160000000000")).peRatio(new BigDecimal("35.20")).epsTtm(new BigDecimal("12.08"))
                    .dividendYieldPercent(new BigDecimal("0.72")).weekHigh52(new BigDecimal("468.3500")).weekLow52(new BigDecimal("366.5000")).build();
            case "GOOGL" -> StockResearchReport.builder().stock(stock).analystFirm("JPMorgan")
                    .rating(RecommendationRating.HOLD).targetPrice(new BigDecimal("185.00")).reportDate(reportDate)
                    .summary("Search remains the core cash engine and Cloud has turned solidly profitable, but heavy AI capital spending and ongoing antitrust litigation cloud the multiple expansion story. We see balanced risk/reward at current levels.")
                    .marketCap(new BigDecimal("2150000000000")).peRatio(new BigDecimal("24.10")).epsTtm(new BigDecimal("7.20"))
                    .dividendYieldPercent(new BigDecimal("0.48")).weekHigh52(new BigDecimal("191.7500")).weekLow52(new BigDecimal("130.6700")).build();
            case "AMZN" -> StockResearchReport.builder().stock(stock).analystFirm("Barclays")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("220.00")).reportDate(reportDate)
                    .summary("AWS growth is reaccelerating alongside improving retail segment margins from fulfillment network optimization. Advertising continues to scale as a high-margin contributor. We view the risk/reward skewed positively into next earnings.")
                    .marketCap(new BigDecimal("1950000000000")).peRatio(new BigDecimal("42.80")).epsTtm(new BigDecimal("4.38"))
                    .dividendYieldPercent(BigDecimal.ZERO).weekHigh52(new BigDecimal("201.2000")).weekLow52(new BigDecimal("151.6100")).build();
            case "TSLA" -> StockResearchReport.builder().stock(stock).analystFirm("Wells Fargo")
                    .rating(RecommendationRating.SELL).targetPrice(new BigDecimal("180.00")).reportDate(reportDate)
                    .summary("Persistent price cuts to defend delivery volumes continue to compress automotive gross margins, and competition in the EV market has intensified globally. We view the current valuation as pricing in optionality (FSD, robotaxi, energy storage) well ahead of proven execution.")
                    .marketCap(new BigDecimal("780000000000")).peRatio(new BigDecimal("68.50")).epsTtm(new BigDecimal("3.59"))
                    .dividendYieldPercent(BigDecimal.ZERO).weekHigh52(new BigDecimal("299.2900")).weekLow52(new BigDecimal("138.8000")).build();
            case "JPM" -> StockResearchReport.builder().stock(stock).analystFirm("Citi")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("225.00")).reportDate(reportDate)
                    .summary("Net interest income remains resilient even as rate cuts approach, supported by disciplined deposit pricing and strong capital markets activity. Credit quality trends are stable and capital return capacity is among the best in the sector.")
                    .marketCap(new BigDecimal("560000000000")).peRatio(new BigDecimal("12.10")).epsTtm(new BigDecimal("16.20"))
                    .dividendYieldPercent(new BigDecimal("2.35")).weekHigh52(new BigDecimal("215.8500")).weekLow52(new BigDecimal("142.3000")).build();
            case "V" -> StockResearchReport.builder().stock(stock).analystFirm("Bank of America")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("320.00")).reportDate(reportDate)
                    .summary("Cross-border payment volumes have fully normalized post-pandemic and value-added services continue to diversify the revenue base. The network's structurally high margins and pricing power support continued double-digit EPS growth.")
                    .marketCap(new BigDecimal("560000000000")).peRatio(new BigDecimal("29.40")).epsTtm(new BigDecimal("9.66"))
                    .dividendYieldPercent(new BigDecimal("0.75")).weekHigh52(new BigDecimal("316.1300")).weekLow52(new BigDecimal("252.7000")).build();
            case "NFLX" -> StockResearchReport.builder().stock(stock).analystFirm("UBS")
                    .rating(RecommendationRating.HOLD).targetPrice(new BigDecimal("650.00")).reportDate(reportDate)
                    .summary("The password-sharing crackdown tailwind is fading as it laps prior-year comparisons, though the ad-supported tier is scaling nicely and adding a new margin lever. Content spend discipline is supporting healthy free cash flow generation.")
                    .marketCap(new BigDecimal("265000000000")).peRatio(new BigDecimal("42.30")).epsTtm(new BigDecimal("14.43"))
                    .dividendYieldPercent(BigDecimal.ZERO).weekHigh52(new BigDecimal("720.0000")).weekLow52(new BigDecimal("542.0100")).build();
            case "NVDA" -> StockResearchReport.builder().stock(stock).analystFirm("Piper Sandler")
                    .rating(RecommendationRating.BUY).targetPrice(new BigDecimal("1150.00")).reportDate(reportDate)
                    .summary("Data center demand for AI training and inference accelerators continues to outstrip supply, with the next-generation architecture ramp expected to extend the growth runway. Key risks include export restrictions and emerging custom-silicon competition from hyperscalers.")
                    .marketCap(new BigDecimal("2430000000000")).peRatio(new BigDecimal("65.80")).epsTtm(new BigDecimal("15.00"))
                    .dividendYieldPercent(new BigDecimal("0.03")).weekHigh52(new BigDecimal("974.0000")).weekLow52(new BigDecimal("393.3200")).build();
            case "BAC" -> StockResearchReport.builder().stock(stock).analystFirm("Deutsche Bank")
                    .rating(RecommendationRating.HOLD).targetPrice(new BigDecimal("42.00")).reportDate(reportDate)
                    .summary("Consumer banking momentum remains solid and expense discipline is tracking ahead of plan, but net interest income remains sensitive to the pace of rate cuts. Credit quality is normalizing gradually rather than deteriorating sharply.")
                    .marketCap(new BigDecimal("305000000000")).peRatio(new BigDecimal("12.80")).epsTtm(new BigDecimal("3.04"))
                    .dividendYieldPercent(new BigDecimal("2.65")).weekHigh52(new BigDecimal("44.5100")).weekLow52(new BigDecimal("24.9600")).build();
            default -> StockResearchReport.builder().stock(stock).analystFirm("House Research")
                    .rating(RecommendationRating.HOLD).targetPrice(currentPrice).reportDate(reportDate)
                    .summary("No detailed coverage available; rating defaults to Hold pending initiation.")
                    .marketCap(BigDecimal.ZERO).peRatio(BigDecimal.ZERO).epsTtm(BigDecimal.ZERO)
                    .dividendYieldPercent(BigDecimal.ZERO).weekHigh52(currentPrice).weekLow52(currentPrice).build();
        };
    }
}
