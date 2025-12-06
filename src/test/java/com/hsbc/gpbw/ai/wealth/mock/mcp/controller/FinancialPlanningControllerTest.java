package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.FinancialPlanningService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FinancialPlanningController.class)
@Import(RestExceptionHandler.class)
class FinancialPlanningControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FinancialPlanningService financialPlanningService;

    @Test
    void getTemplateReturnsConfiguration() throws Exception {
        QuestionnaireTemplateResponse template = QuestionnaireTemplateResponse.builder()
                .templateId("template")
                .title("Title")
                .description("desc")
                .questionnaire(objectMapper.createObjectNode())
                .build();
        Mockito.when(financialPlanningService.getTemplate()).thenReturn(template);

        mockMvc.perform(get("/api/financial-planning/template"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.templateId").value("template"));

        verify(financialPlanningService).getTemplate();
    }

    @Test
    void createQuestionnaireDelegatesToService() throws Exception {
        QuestionnaireResponse response = QuestionnaireResponse.builder()
                .questionnaireId("qid")
                .customerNumber("CUST-1")
                .title("Title")
                .riskProfile("Moderate")
                .questionnaireData(objectMapper.createObjectNode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        Mockito.when(financialPlanningService.createQuestionnaire(any())).thenReturn(response);

        String body = """
                {
                  "customerNumber": "CUST-1",
                  "title": "Title",
                  "riskProfile": "Moderate",
                  "questionnaireData": "{\\"key\\":\\"value\\"}"
                }
                """;

        mockMvc.perform(post("/api/financial-planning/questionnaires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.questionnaireId").value("qid"));

        verify(financialPlanningService).createQuestionnaire(any(CreateQuestionnaireRequest.class));
    }

    @Test
    void updateQuestionnaireDelegates() throws Exception {
        QuestionnaireResponse response = QuestionnaireResponse.builder()
                .questionnaireId("qid")
                .customerNumber("CUST-1")
                .title("Updated")
                .riskProfile("Low")
                .questionnaireData(objectMapper.createObjectNode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        Mockito.when(financialPlanningService.updateQuestionnaire(eq("qid"), any())).thenReturn(response);

        String body = """
                {
                  "customerNumber": "CUST-1",
                  "title": "Updated"
                }
                """;

        mockMvc.perform(put("/api/financial-planning/questionnaires/qid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        verify(financialPlanningService).updateQuestionnaire(eq("qid"), any(UpdateQuestionnaireRequest.class));
    }

    @Test
    void getHistoryReturnsCustomerQuestionnaires() throws Exception {
        Mockito.when(financialPlanningService.getHistory("CUST-1"))
                .thenReturn(List.of(QuestionnaireResponse.builder()
                        .questionnaireId("id")
                        .customerNumber("CUST-1")
                        .title("Title")
                        .riskProfile("Moderate")
                        .questionnaireData(objectMapper.createObjectNode())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()));

        mockMvc.perform(get("/api/financial-planning/customers/CUST-1/questionnaires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerNumber").value("CUST-1"));

        verify(financialPlanningService).getHistory("CUST-1");
    }

    @Test
    void getQuestionnaireReturnsSingleRecord() throws Exception {
        QuestionnaireResponse response = QuestionnaireResponse.builder()
                .questionnaireId("id")
                .customerNumber("CUST-1")
                .title("Title")
                .riskProfile("Moderate")
                .questionnaireData(objectMapper.createObjectNode())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        Mockito.when(financialPlanningService.getQuestionnaire("CUST-1", "id")).thenReturn(response);

        mockMvc.perform(get("/api/financial-planning/customers/CUST-1/questionnaires/id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionnaireId").value("id"));

        verify(financialPlanningService).getQuestionnaire("CUST-1", "id");
    }
}
