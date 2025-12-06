package com.hsbc.gpbw.ai.wealth.mock.mcp.mcp.tools;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.FinancialPlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FinancialPlanningMcpTools {

    private final FinancialPlanningService financialPlanningService;

    @Tool(name = "get_financial_template", description = "Retrieve the standard financial planning questionnaire template.")
    public QuestionnaireTemplateResponse getTemplate() {
        return financialPlanningService.getTemplate();
    }

    @Tool(name = "create_financial_questionnaire", description = "Create a new financial planning questionnaire for a customer.")
    public QuestionnaireResponse createQuestionnaire(String customerNumber,
                                                     String title,
                                                     @Nullable String riskProfile,
                                                     String questionnaireData) {
        CreateQuestionnaireRequest request = new CreateQuestionnaireRequest(customerNumber, title, riskProfile, questionnaireData);
        return financialPlanningService.createQuestionnaire(request);
    }

    @Tool(name = "update_financial_questionnaire", description = "Update fields on an existing financial planning questionnaire.")
    public QuestionnaireResponse updateQuestionnaire(String customerNumber,
                                                     String questionnaireId,
                                                     @Nullable String title,
                                                     @Nullable String riskProfile,
                                                     @Nullable String questionnaireData) {
        UpdateQuestionnaireRequest request = new UpdateQuestionnaireRequest(customerNumber, title, riskProfile, questionnaireData);
        return financialPlanningService.updateQuestionnaire(questionnaireId, request);
    }

    @Tool(name = "list_financial_questionnaires", description = "List historical financial planning questionnaires for a customer.")
    public List<QuestionnaireResponse> listQuestionnaires(String customerNumber) {
        return financialPlanningService.getHistory(customerNumber);
    }

    @Tool(name = "get_financial_questionnaire", description = "Retrieve a specific financial planning questionnaire by id.")
    public QuestionnaireResponse getQuestionnaire(String customerNumber, String questionnaireId) {
        return financialPlanningService.getQuestionnaire(customerNumber, questionnaireId);
    }
}
