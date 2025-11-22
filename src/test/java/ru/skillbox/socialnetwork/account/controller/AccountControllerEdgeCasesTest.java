package ru.skillbox.socialnetwork.account.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.skillbox.socialnetwork.account.dto.*;
import ru.skillbox.socialnetwork.account.service.AccountService;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerEdgeCasesTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private UUID testUserId = UUID.randomUUID();

    // === ТЕСТЫ ДЛЯ КРАЙНИХ СЛУЧАЕВ БЕЗОПАСНОСТИ ===

    @Test
    void shouldHandleNullAuthenticationInSecurityContext() {
        SecurityContextHolder.clearContext();

        assertThatThrownBy(() -> accountController.getCurrentAccount())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("User not authenticated");
    }

    @Test
    void shouldHandleEmptyUserIdInAuthentication() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("", null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThatThrownBy(() -> accountController.getCurrentAccount())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("User ID not found");
    }

    @Test
    void shouldHandleInvalidUUIDFormatInAuthentication() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("invalid-uuid", null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThatThrownBy(() -> accountController.getCurrentAccount())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Invalid user ID format");
    }

    @Test
    void shouldHandleUnauthenticatedUser() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(testUserId.toString(), null);
        auth.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThatThrownBy(() -> accountController.getCurrentAccount())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("User not authenticated");
    }

    // === ТЕСТЫ ДЛЯ ПОИСКА С ПАГИНАЦИЕЙ ===

    @Test
    void shouldHandleSearchWithAllNullParameters() {
        // Given
        Page<AccountDto> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountService.searchWithPagination(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(emptyPage);

        // When
        PageAccountDto result = accountController.searchAccounts(new HashMap<>());

        // Then
        assertThat(result.totalElements()).isEqualTo(0);
        verify(accountService).searchWithPagination(
                null, null, null, null, null, null, null, null, null, null,
                PageRequest.of(0, 10)
        );
    }

    @Test
    void shouldHandleComplexQueryParameters() {
        // Given
        Map<String, String> params = new HashMap<>();
        params.put("firstName", "John");
        params.put("lastName", "Doe");
        params.put("city", "Moscow");
        params.put("isBlocked", "false");
        params.put("ageFrom", "18");
        params.put("ageTo", "65");
        params.put("page", "2");
        params.put("size", "20");

        Page<AccountDto> page = new PageImpl<>(Collections.singletonList(
                createTestAccountDto(testUserId, "test@example.com")
        ));

        when(accountService.searchWithPagination(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(page);

        // When
        PageAccountDto result = accountController.searchAccounts(params);

        // Then
        assertThat(result.totalElements()).isEqualTo(1);
        verify(accountService).searchWithPagination(
                null, null, "John", "Doe", "Moscow", null, false, null, 65, 18,
                PageRequest.of(2, 20)
        );
    }

    @Test
    void shouldHandleSearchWithRawQueryParameters() {
        // Given
        Map<String, String> params = new HashMap<>();
        params.put("0", "firstName=John&lastName=Doe&page=1");

        Page<AccountDto> page = new PageImpl<>(Collections.singletonList(
                createTestAccountDto(testUserId, "test@example.com")
        ));

        when(accountService.searchWithPagination(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(page);

        // When
        PageAccountDto result = accountController.searchAccounts(params);

        // Then
        assertThat(result.totalElements()).isEqualTo(1);
        verify(accountService).searchWithPagination(
                null, null, "John", "Doe", null, null, null, null, null, null,
                PageRequest.of(1, 10)
        );
    }

    // === ТЕСТЫ ДЛЯ КРАЙНИХ СЛУЧАЕВ С ПАГИНАЦИЕЙ ===

    @Test
    void shouldHandleGetAllWithDefaultPagination() throws Exception {
        // Given
        Page<AccountDto> page = new PageImpl<>(
                Collections.singletonList(createTestAccountDto(testUserId, "test@example.com")),
                PageRequest.of(0, 10),
                1  // total elements
        );
        when(accountService.getAll(0, 10)).thenReturn(page);

        // When
        PageAccountDto result = accountController.getAllAccounts(0, 10);

        // Then
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.numberOfElements()).isEqualTo(1);
    }

    @Test
    void shouldHandleGetAllWithCustomPagination() throws Exception {
        // Given
        Page<AccountDto> page = new PageImpl<>(Collections.emptyList());
        when(accountService.getAll(5, 25)).thenReturn(page);

        // When
        PageAccountDto result = accountController.getAllAccounts(5, 25);

        // Then
        assertThat(result.totalElements()).isEqualTo(0);
        verify(accountService).getAll(5, 25);
    }

    // === ТЕСТЫ ДЛЯ ОБРАБОТКИ ОШИБОК СЕРВИСА ===

    @Test
    void shouldHandleServiceExceptionWhenGettingAccount() {
        // Given
        when(accountService.getAccountById(testUserId))
                .thenThrow(new RuntimeException("Service unavailable"));

        // When & Then
        assertThatThrownBy(() -> accountController.getAccountById(testUserId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Service unavailable");
    }

    @Test
    void shouldHandleServiceExceptionWhenCreatingAccount() {
        // Given
        AccountDto dto = new AccountDto();
        dto.setEmail("test@example.com");

        when(accountService.createAccount(any(AccountDto.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThatThrownBy(() -> accountController.createAccount(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Database error");
    }

    // === ТЕСТЫ ДЛЯ ПУСТЫХ РЕЗУЛЬТАТОВ ===

    @Test
    void shouldHandleEmptyAccountsList() throws Exception {
        // Given
        Page<AccountDto> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountService.getAll(0, 10)).thenReturn(emptyPage);

        // When
        PageAccountDto result = accountController.getAllAccounts(0, 10);

        // Then
        assertThat(result.totalElements()).isEqualTo(0);
        assertThat(result.content()).isEmpty();
        assertThat(result.empty()).isTrue();
    }

    @Test
    void shouldHandleEmptySearchResults() throws Exception {
        // Given
        AccountByFilterDto filterDto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("NonExistent");
        filterDto.setAccountSearchDto(searchDto);

        Page<AccountDto> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountService.searchByFilter(any(AccountByFilterDto.class))).thenReturn(emptyPage);

        // When
        PageAccountDto result = accountController.searchAccountsByFilter(filterDto);

        // Then
        assertThat(result.totalElements()).isEqualTo(0);
        assertThat(result.content()).isEmpty();
    }

    private AccountDto createTestAccountDto(UUID id, String email) {
        AccountDto dto = new AccountDto();
        dto.setId(id);
        dto.setEmail(email);
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setRegDate(LocalDateTime.now());
        return dto;
    }
}