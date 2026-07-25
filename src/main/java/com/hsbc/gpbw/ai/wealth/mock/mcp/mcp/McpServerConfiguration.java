package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp;

import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.FinancialPlanningMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.MarketDataMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.PortfolioMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.ProductMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.ResearchMcpTools;
import com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools.TradingMcpTools;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.transport.WebMvcStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.Implementation;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Configuration
public class McpServerConfiguration {

    private static final Duration DEFAULT_KEEP_ALIVE = Duration.ofSeconds(30);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(20);

    private final ObjectMapper objectMapper;

    public McpServerConfiguration(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public ToolCallbackProvider tradingToolCallbackProvider(TradingMcpTools tradingMcpTools) {
        return MethodToolCallbackProvider.builder().toolObjects(tradingMcpTools).build();
    }

    @Bean
    public ToolCallbackProvider productToolCallbackProvider(ProductMcpTools productMcpTools) {
        return MethodToolCallbackProvider.builder().toolObjects(productMcpTools).build();
    }

    @Bean
    public ToolCallbackProvider portfolioToolCallbackProvider(PortfolioMcpTools portfolioMcpTools) {
        return MethodToolCallbackProvider.builder().toolObjects(portfolioMcpTools).build();
    }

    @Bean
    public ToolCallbackProvider financialPlanningToolCallbackProvider(FinancialPlanningMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }

    @Bean
    public ToolCallbackProvider marketDataToolCallbackProvider(MarketDataMcpTools marketDataMcpTools) {
        return MethodToolCallbackProvider.builder().toolObjects(marketDataMcpTools).build();
    }

    @Bean
    public ToolCallbackProvider researchToolCallbackProvider(ResearchMcpTools researchMcpTools) {
        return MethodToolCallbackProvider.builder().toolObjects(researchMcpTools).build();
    }

    @Bean
    public RouterFunction<ServerResponse> tradingMcpRouterFunction(ToolCallbackProvider tradingToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/trading", "trading-mcp-server",
                "Trading operations for wealth order management.", tradingToolCallbackProvider);
    }

    @Bean
    public RouterFunction<ServerResponse> productMcpRouterFunction(ToolCallbackProvider productToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/products", "product-mcp-server",
                "Product catalogue queries for stocks.", productToolCallbackProvider);
    }

    @Bean
    public RouterFunction<ServerResponse> portfolioMcpRouterFunction(ToolCallbackProvider portfolioToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/portfolio", "portfolio-mcp-server",
                "Portfolio insights and holdings.", portfolioToolCallbackProvider);
    }

    @Bean
    public RouterFunction<ServerResponse> financialPlanningMcpRouterFunction(
            ToolCallbackProvider financialPlanningToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/financial-planning",
                "financial-planning-mcp-server", "Financial planning questionnaire management.",
                financialPlanningToolCallbackProvider);
    }

    @Bean
    public RouterFunction<ServerResponse> marketDataMcpRouterFunction(ToolCallbackProvider marketDataToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/market-data", "market-data-mcp-server",
                "Market data quote and price history retrieval.", marketDataToolCallbackProvider);
    }

    @Bean
    public RouterFunction<ServerResponse> researchMcpRouterFunction(ToolCallbackProvider researchToolCallbackProvider) {
        return createSyncStreamableEndpoint("/mcp/research", "research-mcp-server",
                "Analyst research report retrieval.", researchToolCallbackProvider);
    }

    private RouterFunction<ServerResponse> createSyncStreamableEndpoint(String endpoint,
                                                                        String serverName,
                                                                        @Nullable String instructions,
                                                                        ToolCallbackProvider toolCallbackProvider) {
        WebMvcStreamableServerTransportProvider transportProvider = WebMvcStreamableServerTransportProvider.builder()
                .jsonMapper(new io.modelcontextprotocol.json.jackson.JacksonMcpJsonMapper(objectMapper))
                .mcpEndpoint(endpoint)
                .keepAliveInterval(DEFAULT_KEEP_ALIVE)
                .build();

        McpServer.SyncSpecification<?> serverBuilder = McpServer.sync(transportProvider);
        serverBuilder.serverInfo(new Implementation(serverName, "1.1.0"));
        serverBuilder.requestTimeout(DEFAULT_TIMEOUT);

        McpSchema.ServerCapabilities.Builder capabilitiesBuilder = McpSchema.ServerCapabilities.builder();
        capabilitiesBuilder.tools(false);
        serverBuilder.capabilities(capabilitiesBuilder.build());

        if (instructions != null && !instructions.isBlank()) {
            serverBuilder.instructions(instructions);
        }

        ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
        if (callbacks.length > 0) {
            List<McpServerFeatures.SyncToolSpecification> toolSpecifications =
                    McpToolUtils.toSyncToolSpecification(Arrays.asList(callbacks));
            serverBuilder.tools(toolSpecifications);
        }

        serverBuilder.build();
        return transportProvider.getRouterFunction();
    }
}
