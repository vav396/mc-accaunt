package ru.skillbox.socialnetwork.account.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void shouldHandleValidationException() {
        // Given
        ValidationException ex = new ValidationException("Invalid email", "email", "EMAIL_INVALID");

        // When
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleValidationException(ex);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("Validation Failed");
        assertThat(response.getBody().get("message")).isEqualTo("Invalid email");
        assertThat(response.getBody().get("field")).isEqualTo("email");
        assertThat(response.getBody().get("errorCode")).isEqualTo("EMAIL_INVALID");
        assertThat(response.getBody().get("timestamp")).isInstanceOf(LocalDateTime.class);
    }

    @Test
    void shouldCreateValidationExceptionWithAllFields() {
        // Given
        ValidationException ex = new ValidationException("Test message", "testField", "TEST_ERROR");

        // When & Then
        assertThat(ex.getMessage()).isEqualTo("Test message");
        assertThat(ex.getField()).isEqualTo("testField");
        assertThat(ex.getErrorCode()).isEqualTo("TEST_ERROR");
    }
}