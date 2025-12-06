package com.hsbc.gpbw.ai.wealth.mock.mcp.repository;

import com.hsbc.gpbw.ai.wealth.mock.mcp.domain.FinancialPlanningQuestionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FinancialPlanningQuestionnaireRepository extends JpaRepository<FinancialPlanningQuestionnaire, Long> {

    List<FinancialPlanningQuestionnaire> findByCustomer_CustomerNumberOrderByCreatedAtDesc(String customerNumber);

    Optional<FinancialPlanningQuestionnaire> findByCustomer_CustomerNumberAndQuestionnaireId(String customerNumber, String questionnaireId);
}
