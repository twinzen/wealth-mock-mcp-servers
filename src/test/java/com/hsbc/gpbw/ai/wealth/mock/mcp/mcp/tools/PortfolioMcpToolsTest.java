package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.HoldingResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.PortfolioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioMcpToolsTest {

    @Mock
    private PortfolioService portfolioService;

    private PortfolioMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new PortfolioMcpTools(portfolioService);
    }

    @Test
    void getHoldingsDelegatesToService() {
        when(portfolioService.getHoldings("CUST-1")).thenReturn(List.of(HoldingResponse.builder().symbol("AAPL").build()));
        assertThat(tools.getHoldings("CUST-1")).hasSize(1);
        verify(portfolioService).getHoldings("CUST-1");
    }
}
