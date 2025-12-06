package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class QuestionnaireResponse {
    String questionnaireId;
    String customerNumber;
    String title;
    String riskProfile;
    JsonNode questionnaireData;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
