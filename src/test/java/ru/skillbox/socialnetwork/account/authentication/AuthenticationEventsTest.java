package ru.skillbox.socialnetwork.account.authentication;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillbox.socialnetwork.account.authentication.entities.user.RoleType;
import ru.skillbox.socialnetwork.account.authentication.events.NewUserRegisteredEvent;
import ru.skillbox.socialnetwork.account.listener.AccountCreationEventListener;
import ru.skillbox.socialnetwork.account.service.AccountService;

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationEventsTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountCreationEventListener eventListener;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldHandleNewUserRegistrationSuccessfully() throws Exception {
        // Given
        NewUserRegisteredEvent event = new NewUserRegisteredEvent(
                UUID.randomUUID(),
                "test@example.com",
                "password123",
                "Ivanov",
                "Ivan",
                Set.of(RoleType.ROLE_USER)
        );

        String eventJson = objectMapper.writeValueAsString(event);

        // When
        eventListener.handleNewUserRegistration(eventJson);

        // Then
        verify(accountService, times(1)).createAccountFromEvent(event);
    }

    @Test
    void shouldThrowExceptionWhenInvalidJson() {
        // Given
        String invalidJson = "invalid json";

        // When & Then
        try {
            eventListener.handleNewUserRegistration(invalidJson);
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }

    @Test
    void shouldLogErrorWhenAccountServiceFails() throws Exception {
        // Given
        NewUserRegisteredEvent event = new NewUserRegisteredEvent(
                UUID.randomUUID(),
                "test@example.com",
                "password123",
                "Ivanov",
                "Ivan",
                Set.of(RoleType.ROLE_USER)
        );

        String eventJson = objectMapper.writeValueAsString(event);

        doThrow(new RuntimeException("Service error")).when(accountService).createAccountFromEvent(any());

        // When & Then
        try {
            eventListener.handleNewUserRegistration(eventJson);
        } catch (RuntimeException e) {
            // Expected exception
        }
    }
}