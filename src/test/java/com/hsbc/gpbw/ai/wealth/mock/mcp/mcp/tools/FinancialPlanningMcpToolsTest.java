package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.FinancialPlanningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialPlanningMcpToolsTest {

    @Mock
    private FinancialPlanningService financialPlanningService;

    private FinancialPlanningMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new FinancialPlanningMcpTools(financialPlanningService);
    }

    @Test
    void getTemplateDelegates() {
        QuestionnaireTemplateResponse template = QuestionnaireTemplateResponse.builder()
                .templateId("id")
                .questionnaire(new ObjectMapper().createObjectNode())
                .build();
        when(financialPlanningService.getTemplate()).thenReturn(template);

        assertThat(tools.getTemplate()).isEqualTo(template);
        verify(financialPlanningService).getTemplate();
    }

    @Test
    void createQuestionnaireDelegates() {
        QuestionnaireResponse response = QuestionnaireResponse.builder().questionnaireId("id").build();
        when(financialPlanningService.createQuestionnaire(any(CreateQuestionnaireRequest.class))).thenReturn(response);

        QuestionnaireResponse result = tools.createQuestionnaire("CUST", "Title", "Moderate", "{}" );
        assertThat(result).isEqualTo(response);
        verify(financialPlanningService).createQuestionnaire(any(CreateQuestionnaireRequest.class));
    }

    @Test
    void updateQuestionnaireDelegates() {
        QuestionnaireResponse response = QuestionnaireResponse.builder().title("New").build();
        when(financialPlanningService.updateQuestionnaire(any(String.class), any(UpdateQuestionnaireRequest.class))).thenReturn(response);

        QuestionnaireResponse result = tools.updateQuestionnaire("id", "CUST", "Title", "Low", "{}" );
        assertThat(result).isEqualTo(response);
        verify(financialPlanningService).updateQuestionnaire(any(String.class), any(UpdateQuestionnaireRequest.class));
    }

    @Test
    void listQuestionnairesDelegates() {
        when(financialPlanningService.getHistory("CUST")).thenReturn(List.of());
        assertThat(tools.listQuestionnaires("CUST")).isEmpty();
        verify(financialPlanningService).getHistory("CUST");
    }

    @Test
    void getQuestionnaireDelegates() {
        QuestionnaireResponse response = QuestionnaireResponse.builder().questionnaireId("id").build();
        when(financialPlanningService.getQuestionnaire("CUST", "id")).thenReturn(response);
        assertThat(tools.getQuestionnaire("CUST", "id")).isEqualTo(response);
        verify(financialPlanningService).getQuestionnaire("CUST", "id");
    }
}
