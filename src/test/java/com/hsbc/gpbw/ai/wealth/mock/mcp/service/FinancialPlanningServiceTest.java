package com.hsbc.gpbw.ai.wealth.mock.mcp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.Customer;
import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.FinancialPlanningQuestionnaire;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.CustomerRepository;
import com.hsbc.gpbw.ai.wealth.mock.mcp.repository.FinancialPlanningQuestionnaireRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialPlanningServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private FinancialPlanningQuestionnaireRepository questionnaireRepository;

    private FinancialPlanningService service;

    private Customer customer;

    @BeforeEach
    void setUp() {
        service = new FinancialPlanningService(customerRepository, questionnaireRepository, new ObjectMapper());
        customer = Customer.builder().id(1L).customerNumber("CUST-1").build();
    }

    @Test
    void getTemplateReturnsStaticTemplate() {
        QuestionnaireTemplateResponse template = service.getTemplate();
        assertThat(template.getTemplateId()).isEqualTo("fp-template-v1");
        assertThat(template.getQuestionnaire().size()).isGreaterThan(0);
    }

    @Test
    void createQuestionnairePersistsEntity() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(questionnaireRepository.save(any(FinancialPlanningQuestionnaire.class)))
                .thenAnswer(invocation -> {
                    FinancialPlanningQuestionnaire entity = invocation.getArgument(0);
                    entity.setId(10L);
                    return entity;
                });

        CreateQuestionnaireRequest request = new CreateQuestionnaireRequest("CUST-1", "Title", "Moderate", "{}" );
        QuestionnaireResponse response = service.createQuestionnaire(request);

        assertThat(response.getCustomerNumber()).isEqualTo("CUST-1");
        assertThat(response.getTitle()).isEqualTo("Title");
    }

    @Test
    void createQuestionnaireValidatesJson() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        CreateQuestionnaireRequest request = new CreateQuestionnaireRequest("CUST-1", "Title", null, "invalid-json");

        assertThatThrownBy(() -> service.createQuestionnaire(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateQuestionnaireAppliesChanges() {
        FinancialPlanningQuestionnaire questionnaire = FinancialPlanningQuestionnaire.builder()
                .questionnaireId("qid")
                .customer(customer)
                .title("Old")
                .riskProfile("High")
                .questionnaireData("{}")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        when(questionnaireRepository.findByCustomer_CustomerNumberAndQuestionnaireId("CUST-1", "qid"))
                .thenReturn(Optional.of(questionnaire));
        when(questionnaireRepository.save(any(FinancialPlanningQuestionnaire.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateQuestionnaireRequest request = new UpdateQuestionnaireRequest("CUST-1", "New", "Low", "{}" );
        QuestionnaireResponse response = service.updateQuestionnaire("qid", request);

        assertThat(response.getTitle()).isEqualTo("New");
        assertThat(response.getRiskProfile()).isEqualTo("Low");
    }

    @Test
    void getHistoryReturnsResponses() {
        when(customerRepository.findByCustomerNumber("CUST-1")).thenReturn(Optional.of(customer));
        when(questionnaireRepository.findByCustomer_CustomerNumberOrderByCreatedAtDesc("CUST-1"))
                .thenReturn(List.of(FinancialPlanningQuestionnaire.builder()
                        .questionnaireId("id")
                        .customer(customer)
                        .title("Title")
                        .riskProfile("Moderate")
                        .questionnaireData("{}")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()));

        List<QuestionnaireResponse> history = service.getHistory("CUST-1");

        assertThat(history).hasSize(1);
        verify(questionnaireRepository).findByCustomer_CustomerNumberOrderByCreatedAtDesc("CUST-1");
    }

    @Test
    void getQuestionnaireReturnsSingleRecord() {
        when(questionnaireRepository.findByCustomer_CustomerNumberAndQuestionnaireId("CUST-1", "id"))
                .thenReturn(Optional.of(FinancialPlanningQuestionnaire.builder()
                        .questionnaireId("id")
                        .customer(customer)
                        .title("Title")
                        .riskProfile("Moderate")
                        .questionnaireData("{}")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()));

        QuestionnaireResponse response = service.getQuestionnaire("CUST-1", "id");
        assertThat(response.getQuestionnaireId()).isEqualTo("id");
    }

    @Test
    void getQuestionnaireThrowsWhenMissing() {
        when(questionnaireRepository.findByCustomer_CustomerNumberAndQuestionnaireId("CUST-1", "id"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getQuestionnaire("CUST-1", "id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
