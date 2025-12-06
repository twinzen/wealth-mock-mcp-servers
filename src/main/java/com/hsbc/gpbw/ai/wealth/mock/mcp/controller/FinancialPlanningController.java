package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.CreateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.QuestionnaireTemplateResponse;
import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.UpdateQuestionnaireRequest;
import com.hsbc.gpbw.ai.wealth.mock.mcp.service.FinancialPlanningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/financial-planning")
@RequiredArgsConstructor
public class FinancialPlanningController {

    private final FinancialPlanningService financialPlanningService;

    @GetMapping("/template")
    public QuestionnaireTemplateResponse getTemplate() {
        return financialPlanningService.getTemplate();
    }

    @PostMapping("/questionnaires")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionnaireResponse createQuestionnaire(@Valid @RequestBody CreateQuestionnaireRequest request) {
        return financialPlanningService.createQuestionnaire(request);
    }

    @PutMapping("/questionnaires/{questionnaireId}")
    public QuestionnaireResponse updateQuestionnaire(@PathVariable String questionnaireId,
                                                     @Valid @RequestBody UpdateQuestionnaireRequest request) {
        return financialPlanningService.updateQuestionnaire(questionnaireId, request);
    }

    @GetMapping("/customers/{customerNumber}/questionnaires")
    public List<QuestionnaireResponse> getHistory(@PathVariable String customerNumber) {
        return financialPlanningService.getHistory(customerNumber);
    }

    @GetMapping("/customers/{customerNumber}/questionnaires/{questionnaireId}")
    public QuestionnaireResponse getQuestionnaire(@PathVariable String customerNumber,
                                                  @PathVariable String questionnaireId) {
        return financialPlanningService.getQuestionnaire(customerNumber, questionnaireId);
    }
}
