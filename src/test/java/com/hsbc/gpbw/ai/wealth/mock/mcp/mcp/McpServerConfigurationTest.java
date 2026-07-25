package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.FinancialPlanningMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.MarketDataMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.PortfolioMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.ProductMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.ResearchMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.TradingMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.FinancialPlanningService;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.MarketDataService;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.PortfolioService;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ProductService;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ResearchService;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.TradingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class McpServerConfigurationTest {

    private McpServerConfiguration configuration;

    @BeforeEach
    void setUp() {
        configuration = new McpServerConfiguration(new ObjectMapper());
    }

    @Test
    void tradingToolProviderExposesCallbacks() {
        TradingMcpTools tools = new TradingMcpTools(mock(TradingService.class));
        ToolCallbackProvider provider = configuration.tradingToolCallbackProvider(tools);
        assertThat(provider.getToolCallbacks()).isNotEmpty();
    }

    @Test
    void routerFunctionsAreCreatedForEachEndpoint() {
        ToolCallbackProvider tradingProvider = configuration.tradingToolCallbackProvider(new TradingMcpTools(mock(TradingService.class)));
        ToolCallbackProvider productProvider = configuration.productToolCallbackProvider(new ProductMcpTools(mock(ProductService.class)));
        ToolCallbackProvider portfolioProvider = configuration.portfolioToolCallbackProvider(new PortfolioMcpTools(mock(PortfolioService.class)));
        ToolCallbackProvider financialProvider = configuration.financialPlanningToolCallbackProvider(new FinancialPlanningMcpTools(mock(FinancialPlanningService.class)));
        ToolCallbackProvider marketProvider = configuration.marketDataToolCallbackProvider(new MarketDataMcpTools(mock(MarketDataService.class)));
        ToolCallbackProvider researchProvider = configuration.researchToolCallbackProvider(new ResearchMcpTools(mock(ResearchService.class)));

        RouterFunction<ServerResponse> tradingRouter = configuration.tradingMcpRouterFunction(tradingProvider);
        RouterFunction<ServerResponse> productRouter = configuration.productMcpRouterFunction(productProvider);
        RouterFunction<ServerResponse> portfolioRouter = configuration.portfolioMcpRouterFunction(portfolioProvider);
        RouterFunction<ServerResponse> financialRouter = configuration.financialPlanningMcpRouterFunction(financialProvider);
        RouterFunction<ServerResponse> marketRouter = configuration.marketDataMcpRouterFunction(marketProvider);
        RouterFunction<ServerResponse> researchRouter = configuration.researchMcpRouterFunction(researchProvider);

        assertThat(tradingRouter).isNotNull();
        assertThat(productRouter).isNotNull();
        assertThat(portfolioRouter).isNotNull();
        assertThat(financialRouter).isNotNull();
        assertThat(marketRouter).isNotNull();
        assertThat(researchRouter).isNotNull();
    }

    @Test
    void createSyncStreamableEndpointHandlesEmptyCallbacks() {
        ToolCallbackProvider emptyProvider = () -> new org.springframework.ai.tool.ToolCallback[0];
        RouterFunction<ServerResponse> router = ReflectionTestUtils.invokeMethod(configuration,
                "createSyncStreamableEndpoint",
                "/mcp/test", "test-server", null, emptyProvider);
        assertThat(router).isNotNull();
    }
}
