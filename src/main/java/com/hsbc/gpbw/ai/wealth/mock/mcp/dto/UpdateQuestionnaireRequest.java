package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Value;

@Value
public class UpdateQuestionnaireRequest {
    @NotBlank
    @Size(max = 32)
    String customerNumber;

    @Size(max = 128)
    String title;

    @Size(max = 64)
    String riskProfile;

    String questionnaireData;
}
