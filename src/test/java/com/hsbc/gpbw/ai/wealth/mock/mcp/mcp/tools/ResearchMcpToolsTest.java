package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockResearchReportResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ResearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResearchMcpToolsTest {

    @Mock
    private ResearchService researchService;

    private ResearchMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new ResearchMcpTools(researchService);
    }

    @Test
    void getStockResearchReportDelegatesToService() {
        StockResearchReportResponse response = StockResearchReportResponse.builder().symbol("AAPL").build();
        when(researchService.getResearchReport("AAPL")).thenReturn(response);

        assertThat(tools.getStockResearchReport("AAPL")).isEqualTo(response);
        verify(researchService).getResearchReport("AAPL");
    }
}
