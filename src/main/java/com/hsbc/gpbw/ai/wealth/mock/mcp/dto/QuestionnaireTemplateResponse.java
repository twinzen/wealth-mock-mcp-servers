package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class QuestionnaireTemplateResponse {
    String templateId;
    String title;
    String description;
    JsonNode questionnaire;
}
