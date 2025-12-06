package com.hsbc.gpbw.ai.wealth.mock.mcp.controller;

import com.hsbc.gpbw.ai.wealth.mock.mcp.dto.ApiError;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.BusinessRuleException;
import com.hsbc.gpbw.ai.wealth.mock.mcp.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void handleNotFoundReturns404() {
        ResponseEntity<ApiError> response = handler.handleNotFound(new ResourceNotFoundException("missing"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("missing");
    }

    @Test
    void handleBusinessRuleReturns400() {
        ResponseEntity<ApiError> response = handler.handleBusinessRule(new BusinessRuleException("rule"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("rule");
    }

    @Test
    void handleMethodArgumentNotValidCollectsErrors() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "target");
        bindingResult.addError(new FieldError("target", "field", "must not be blank"));

        Method method = Sample.class.getDeclaredMethod("sample", String.class);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(new org.springframework.core.MethodParameter(method, 0), bindingResult);

        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());
        ResponseEntity<Object> response = handler.handleMethodArgumentNotValid(ex, HttpHeaders.EMPTY, HttpStatus.BAD_REQUEST, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        ApiError body = (ApiError) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getDetails()).containsExactly("must not be blank");
    }

    static class Sample {
        public void sample(String value) {
        }
    }
}
