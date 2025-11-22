package ru.skillbox.socialnetwork.account.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.exception.ValidationException;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountValidatorTest {

    @Mock
    private AccountRepository accountRepository;

    @Test
    void shouldValidateCreate_ValidData() {
        // Given
        AccountValidator validator = new AccountValidator(accountRepository);
        AccountDto dto = new AccountDto();
        dto.setEmail("valid@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");

        when(accountRepository.findByEmail("valid@example.com")).thenReturn(Optional.empty());

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validateCreate(dto));
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        // Given
        AccountValidator validator = new AccountValidator(accountRepository);
        AccountDto dto = new AccountDto();
        dto.setEmail("existing@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");

        when(accountRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new ru.skillbox.socialnetwork.account.entity.AccountEntity()));

        // When & Then
        assertThatThrownBy(() -> validator.validateCreate(dto))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Email уже используется");
    }

    @Test
    void shouldValidatePassword_Valid() {
        // Given
        AccountValidator validator = new AccountValidator(accountRepository);
        String validPassword = "ValidPass123";

        // When & Then
        assertThatNoException().isThrownBy(() -> validator.validatePassword(validPassword));
    }

    @Test
    void shouldThrowWhenPasswordTooShort() {
        // Given
        AccountValidator validator = new AccountValidator(accountRepository);
        String shortPassword = "Short1";

        // When & Then
        assertThatThrownBy(() -> validator.validatePassword(shortPassword))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("минимум 8 символов");
    }
}