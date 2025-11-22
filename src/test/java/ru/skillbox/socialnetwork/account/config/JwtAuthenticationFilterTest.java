package ru.skillbox.socialnetwork.account.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.skillbox.socialnetwork.account.client.AuthClient;

import java.io.PrintWriter;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private AuthClient authClient;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private PrintWriter printWriter;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldExtractTokenFromAuthorizationHeader() throws Exception {
        // Given
        when(request.getHeader("Authorization")).thenReturn("Bearer test-token-123");
        when(authClient.validateToken("test-token-123")).thenReturn(ResponseEntity.ok(true));
        when(response.getWriter()).thenReturn(printWriter);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(request).getHeader("Authorization");
        verify(authClient).validateToken("test-token-123");
    }

    @Test
    void shouldReturnNullWhenNoAuthorizationHeader() throws Exception {
        // Given
        when(request.getHeader("Authorization")).thenReturn(null);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(request).getHeader("Authorization");
        verify(authClient, never()).validateToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldReturnNullWhenAuthorizationHeaderDoesNotStartWithBearer() throws Exception {
        // Given
        when(request.getHeader("Authorization")).thenReturn("Basic credentials");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(request).getHeader("Authorization");
        verify(authClient, never()).validateToken(anyString());
        verify(filterChain).doFilter(request, response);
    }


    @Test
    void shouldHandleExceptionDuringTokenValidation() throws Exception {
        // Given
        when(request.getHeader("Authorization")).thenReturn("Bearer test-token");
        when(authClient.validateToken("test-token")).thenThrow(new RuntimeException("Service unavailable"));
        when(response.getWriter()).thenReturn(printWriter);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(authClient).validateToken("test-token");
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(printWriter).write("Invalid or expired token");
    }

    @Test
    void shouldExtractUserIdFromValidToken() throws Exception {
        // Given
        String validToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(authClient.validateToken(validToken)).thenReturn(ResponseEntity.ok(true));
        when(response.getWriter()).thenReturn(printWriter);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(authClient).validateToken(validToken);

    }

    @Test
    void shouldHandleInvalidJwtFormat() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + invalidToken);
        when(authClient.validateToken(invalidToken)).thenReturn(ResponseEntity.ok(true));
        when(response.getWriter()).thenReturn(printWriter);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(authClient).validateToken(invalidToken);

    }
}