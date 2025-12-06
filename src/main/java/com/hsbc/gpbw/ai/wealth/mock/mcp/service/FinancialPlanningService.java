package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.FinancialPlanningQuestionnaire;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.FinancialPlanningQuestionnaireRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FinancialPlanningService {

    private static final String TEMPLATE_ID = "fp-template-v1";
    private static final String TEMPLATE_JSON = """
            {
              \"sections\": [
                {
                  \"title\": \"Personal Information\",
                  \"questions\": [
                    {\"id\": \"firstName\", \"text\": \"First Name\", \"type\": \"text\"},
                    {\"id\": \"lastName\", \"text\": \"Last Name\", \"type\": \"text\"},
                    {\"id\": \"age\", \"text\": \"Age\", \"type\": \"number\"}
                  ]
                },
                {
                  \"title\": \"Financial Goals\",
                  \"questions\": [
                    {\"id\": \"primaryGoal\", \"text\": \"Primary financial goal\", \"type\": \"select\", \"options\": [\"Retirement\", \"Education\", \"Wealth Accumulation\"]},
                    {\"id\": \"secondaryGoals\", \"text\": \"Secondary goals\", \"type\": \"multi-select\", \"options\": [\"Emergency Fund\", \"Vacation\", \"Home Purchase\"]}
                  ]
                },
                {
                  \"title\": \"Risk Tolerance\",
                  \"questions\": [
                    {\"id\": \"riskComfort\", \"text\": \"How comfortable are you with investment risk?\", \"type\": \"scale\", \"min\": 1, \"max\": 5}
                  ]
                }
              ]
            }
            """;

    private final CustomerRepository customerRepository;
    private final FinancialPlanningQuestionnaireRepository questionnaireRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public QuestionnaireTemplateResponse getTemplate() {
        return QuestionnaireTemplateResponse.builder()
                .templateId(TEMPLATE_ID)
                .title("Comprehensive Financial Planning Questionnaire")
                .description("Standardized questionnaire capturing client goals, risk tolerance, and profile.")
                .questionnaire(readJson(TEMPLATE_JSON))
                .build();
    }

    @Transactional
    public QuestionnaireResponse createQuestionnaire(CreateQuestionnaireRequest request) {
        Customer customer = findCustomer(request.getCustomerNumber());
        validateJson(request.getQuestionnaireData());

        FinancialPlanningQuestionnaire questionnaire = FinancialPlanningQuestionnaire.builder()
                .customer(customer)
                .questionnaireId(UUID.randomUUID().toString())
                .title(request.getTitle())
                .riskProfile(request.getRiskProfile())
                .questionnaireData(request.getQuestionnaireData())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return toResponse(questionnaireRepository.save(questionnaire));
    }

    @Transactional
    public QuestionnaireResponse updateQuestionnaire(String questionnaireId, UpdateQuestionnaireRequest request) {
        FinancialPlanningQuestionnaire questionnaire = questionnaireRepository
                .findByCustomer_CustomerNumberAndQuestionnaireId(request.getCustomerNumber(), questionnaireId)
                .orElseThrow(() -> new ResourceNotFoundException("Questionnaire %s not found for customer %s".formatted(questionnaireId, request.getCustomerNumber())));

        if (request.getTitle() != null) {
            questionnaire.setTitle(request.getTitle());
        }
        if (request.getRiskProfile() != null) {
            questionnaire.setRiskProfile(request.getRiskProfile());
        }
        if (request.getQuestionnaireData() != null) {
            validateJson(request.getQuestionnaireData());
            questionnaire.setQuestionnaireData(request.getQuestionnaireData());
        }

        questionnaire.setUpdatedAt(LocalDateTime.now());
        return toResponse(questionnaireRepository.save(questionnaire));
    }

    @Transactional(readOnly = true)
    public List<QuestionnaireResponse> getHistory(String customerNumber) {
        findCustomer(customerNumber);
        return questionnaireRepository.findByCustomer_CustomerNumberOrderByCreatedAtDesc(customerNumber)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionnaireResponse getQuestionnaire(String customerNumber, String questionnaireId) {
        return questionnaireRepository.findByCustomer_CustomerNumberAndQuestionnaireId(customerNumber, questionnaireId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Questionnaire %s not found for customer %s".formatted(questionnaireId, customerNumber)));
    }

    private QuestionnaireResponse toResponse(FinancialPlanningQuestionnaire questionnaire) {
        return QuestionnaireResponse.builder()
                .questionnaireId(questionnaire.getQuestionnaireId())
                .customerNumber(questionnaire.getCustomer().getCustomerNumber())
                .title(questionnaire.getTitle())
                .riskProfile(questionnaire.getRiskProfile())
                .questionnaireData(readJson(questionnaire.getQuestionnaireData()))
                .createdAt(questionnaire.getCreatedAt())
                .updatedAt(questionnaire.getUpdatedAt())
                .build();
    }

    private void validateJson(String payload) {
        readJson(payload);
    }

    private JsonNode readJson(String payload) {
        try {
            return objectMapper.readTree(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid JSON payload provided", e);
        }
    }

    private Customer findCustomer(String customerNumber) {
        return customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer %s not found".formatted(customerNumber)));
    }
}
