package com.hsbc.gpbw.ai.wealth.mock.mcp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Value;

@Value
public class CreateQuestionnaireRequest {
    @NotBlank
    @Size(max = 32)
    String customerNumber;

    @NotBlank
    @Size(max = 128)
    String title;

    @Size(max = 64)
    String riskProfile;

    @NotBlank
    String questionnaireData;
}
