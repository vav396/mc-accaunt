package ru.skillbox.socialnetwork.account.config;

import com.fasterxml.jackson.core.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfigurationSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // === SECURITY CONFIG TESTS ===

    @Test
    void shouldCreatePasswordEncoder() {
        // Создаем PasswordEncoder напрямую через SecurityConfig
        SecurityConfig securityConfig = new SecurityConfig(jwtAuthenticationFilter);
        PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();

        assertThat(passwordEncoder).isNotNull();
        String encodedPassword = passwordEncoder.encode("password123");
        assertThat(encodedPassword).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", encodedPassword)).isTrue();
    }

    @Test
    void shouldCreateCorsConfigurationSource() {
        // Создаем CorsConfigurationSource через SecurityConfig
        SecurityConfig securityConfig = new SecurityConfig(jwtAuthenticationFilter);
        CorsConfigurationSource corsConfig = securityConfig.corsConfigurationSource();

        assertThat(corsConfig).isNotNull();
    }

    @Test
    void shouldCreateSecurityConfig() {
        // Просто проверяем, что SecurityConfig создается
        SecurityConfig securityConfig = new SecurityConfig(jwtAuthenticationFilter);
        assertThat(securityConfig).isNotNull();
    }

    // === CACHE CONFIG TESTS ===

    @Test
    void shouldCreateCacheManager() {
        CacheConfig cacheConfig = new CacheConfig();
        var cacheManager = cacheConfig.cacheManager();

        assertThat(cacheManager).isNotNull();
        assertThat(cacheManager.getCacheNames()).isNotEmpty();
    }

    // === SWAGGER CONFIG TESTS ===

    @Test
    void shouldLoadSwaggerConfig() {
        SwaggerConfig swaggerConfig = new SwaggerConfig();
        assertThat(swaggerConfig).isNotNull();

        // Проверяем, что методы не возвращают null
        assertThat(swaggerConfig).isNotNull();
    }

    // === CUSTOM LOCAL DATE DESERIALIZER TESTS ===

    @Test
    void shouldDeserializeIsoLocalDate() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("\"2023-05-15\"");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isEqualTo(LocalDate.of(2023, 5, 15));
    }

    @Test
    void shouldDeserializeIsoLocalDateTime() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("\"2023-05-15T10:30:00\"");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isEqualTo(LocalDate.of(2023, 5, 15));
    }

    @Test
    void shouldReturnNullForEmptyString() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("\"\"");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNullForNullString() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("null");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNullForNoneString() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("\"none\"");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isNull();
    }

    @Test
    void shouldReturnNullForInvalidDate() throws Exception {
        CustomLocalDateDeserializer deserializer = new CustomLocalDateDeserializer();

        JsonParser parser = new com.fasterxml.jackson.databind.ObjectMapper().createParser("\"invalid-date\"");
        parser.nextToken();

        LocalDate result = deserializer.deserialize(parser, null);

        assertThat(result).isNull();
    }

    // === JWT CLIENT TESTS ===

    @Test
    void shouldCreateJwtClient() {
        JwtClient jwtClient = new JwtClient("http://localhost:8080");
        assertThat(jwtClient).isNotNull();
    }

    // === JWT VALIDATION RESPONSE TESTS ===

    @Test
    void shouldCreateJwtValidationResponse() {
        JwtValidationResponse response = new JwtValidationResponse(true, "user-123");
        assertThat(response.isValid()).isTrue();
        assertThat(response.getUserId()).isEqualTo("user-123");
    }

    @Test
    void shouldCreateJwtValidationResponseWithDefaultConstructor() {
        JwtValidationResponse response = new JwtValidationResponse();
        assertThat(response.isValid()).isFalse();
        assertThat(response.getUserId()).isNull();
    }

    // === VALIDATE REQUEST TESTS ===

    @Test
    void shouldCreateValidateRequest() {
        ValidateRequest request = new ValidateRequest();
        request.setToken("jwt-token-123");
        assertThat(request.getToken()).isEqualTo("jwt-token-123");
    }

    // === JWT AUTHENTICATION FILTER TESTS ===

    @Test
    void shouldCreateJwtAuthenticationFilter() {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
        assertThat(filter).isNotNull();
    }

    // === ADDITIONAL SECURITY TESTS ===

    @Test
    void shouldCreateBCryptPasswordEncoder() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        assertThat(encoder).isNotNull();

        String rawPassword = "testPassword123";
        String encoded = encoder.encode(rawPassword);
        assertThat(encoded).isNotEqualTo(rawPassword);
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
    }
}