package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockDetailResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.StockSummaryResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.ProductService;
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
class ProductMcpToolsTest {

    @Mock
    private ProductService productService;

    private ProductMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new ProductMcpTools(productService);
    }

    @Test
    void listStocksDelegatesToService() {
        when(productService.getStockSummaries()).thenReturn(List.of());
        assertThat(tools.listStocks()).isEmpty();
        verify(productService).getStockSummaries();
    }

    @Test
    void getStockDetailDelegatesToService() {
        StockDetailResponse response = StockDetailResponse.builder().symbol("AAPL").build();
        when(productService.getStockDetail("AAPL")).thenReturn(response);
        assertThat(tools.getStockDetail("AAPL")).isEqualTo(response);
        verify(productService).getStockDetail("AAPL");
    }
}
