package ru.skillbox.socialnetwork.account.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import ru.skillbox.socialnetwork.account.authentication.events.NewUserRegisteredEvent;
import ru.skillbox.socialnetwork.account.authentication.entities.user.RoleType;
import ru.skillbox.socialnetwork.account.dto.*;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;
import ru.skillbox.socialnetwork.account.exception.ValidationException;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceEdgeCasesTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountValidator accountValidator;

    @InjectMocks
    private AccountService accountService;

    private UUID testUserId;
    private AccountEntity testAccountEntity;
    private AccountDto testAccountDto;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();

        testAccountEntity = AccountEntity.builder()
                .id(testUserId)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .isBlocked(false)
                .isDeleted(false)
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .build();

        testAccountDto = new AccountDto();
        testAccountDto.setId(testUserId);
        testAccountDto.setEmail("test@example.com");
        testAccountDto.setFirstName("John");
        testAccountDto.setLastName("Doe");
    }

    // === EDGE CASES ДЛЯ createAccountFromEvent ===

    @Test
    void shouldNotCreateAccountFromEvent_WhenEmailAlreadyExists() {
        NewUserRegisteredEvent event = new NewUserRegisteredEvent(
                testUserId, "existing@example.com", "John", "Doe", null,
                Collections.singleton(RoleType.ROLE_USER)
        );

        when(accountRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(testAccountEntity));

        accountService.createAccountFromEvent(event);

        verify(accountRepository, never()).save(any());
    }

    // === EDGE CASES ДЛЯ getAccountsByIds ===

    @Test
    void shouldReturnEmptyPage_WhenIdsIsNull() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<AccountDto> result = accountService.getAccountsByIds(null, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void shouldReturnEmptyPage_WhenIdsIsEmpty() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<AccountDto> result = accountService.getAccountsByIds(Collections.emptyList(), pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void shouldHandlePaginationCorrectly_WhenFewerResultsThanPageSize() {
        List<UUID> ids = Arrays.asList(testUserId, UUID.randomUUID());
        when(accountRepository.findByIdIn(ids)).thenReturn(Collections.singletonList(testAccountEntity));

        Pageable pageable = PageRequest.of(0, 10);
        Page<AccountDto> result = accountService.getAccountsByIds(ids, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    // === EDGE CASES ДЛЯ createAccount ===

    @Test
    void shouldThrowValidationException_WhenCreateWithInvalidData() {
        AccountDto invalidDto = new AccountDto();
        invalidDto.setEmail("invalid-email");

        doThrow(new ValidationException("Invalid email", "email", "EMAIL_INVALID"))
                .when(accountValidator).validateCreate(invalidDto);

        assertThatThrownBy(() -> accountService.createAccount(invalidDto))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid email");
    }

    // === EDGE CASES ДЛЯ updateCurrentAccount ===

    @Test
    void shouldThrowWhenUpdatingNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.updateCurrentAccount(nonExistentId, testAccountDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    void shouldThrowWhenUpdatingDeletedAccount() {
        testAccountEntity.setIsDeleted(true);
        when(accountRepository.findById(testUserId)).thenReturn(Optional.of(testAccountEntity));

        assertThatThrownBy(() -> accountService.updateCurrentAccount(testUserId, testAccountDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account is deleted");
    }

    @Test
    void shouldThrowWhenUpdatingBlockedAccount() {
        testAccountEntity.setIsBlocked(true);
        when(accountRepository.findById(testUserId)).thenReturn(Optional.of(testAccountEntity));

        assertThatThrownBy(() -> accountService.updateCurrentAccount(testUserId, testAccountDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account is blocked");
    }

    // === EDGE CASES ДЛЯ deleteAccount ===

    @Test
    void shouldThrowWhenDeletingNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.deleteAccount(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account not found");
    }

    // === EDGE CASES ДЛЯ blockAccount/unblockAccount ===

    @Test
    void shouldThrowWhenBlockingNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.blockAccount(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    void shouldThrowWhenUnblockingNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.unblockAccount(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account not found");
    }

    // === EDGE CASES ДЛЯ searchByFilter  ===

    @Test
    void shouldHandleEmptyFilterResults() {
        AccountByFilterDto filterDto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("NonExistentName");
        filterDto.setAccountSearchDto(searchDto);
        filterDto.setPageSize(10);

        Page<AccountEntity> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(emptyPage);

        Page<AccountDto> result = accountService.searchByFilter(filterDto);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void shouldUseDefaultPagination_WhenPageSizeIsNull() {
        AccountByFilterDto filterDto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        filterDto.setAccountSearchDto(searchDto);
        filterDto.setPageSize(null);
        filterDto.setPageNumber(null);

        Page<AccountEntity> page = new PageImpl<>(Collections.singletonList(testAccountEntity));
        // Явно указываем тип Specification
        when(accountRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<AccountDto> result = accountService.searchByFilter(filterDto);

        assertThat(result.getContent()).hasSize(1);
        verify(accountRepository).findAll(any(Specification.class), eq(PageRequest.of(0, 10)));
    }

    // === EDGE CASES ДЛЯ searchWithPagination  ===

    @Test
    void shouldHandleEmptySearchWithPaginationResults() {
        Page<AccountEntity> emptyPage = new PageImpl<>(Collections.emptyList());
        // Явно указываем тип Specification
        when(accountRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(emptyPage);

        Page<AccountDto> result = accountService.searchWithPagination(
                null, null, "NonExistent", null, null, null, null, null, null, null,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    // === EDGE CASES ДЛЯ find ===

    @Test
    void shouldReturnEmptyList_WhenFindWithEmptyIds() {
        List<AccountDto> result = accountService.find(Collections.emptyList());

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEmptyList_WhenFindWithNonExistentIds() {
        List<UUID> nonExistentIds = Arrays.asList(UUID.randomUUID(), UUID.randomUUID());
        when(accountRepository.findAllById(nonExistentIds)).thenReturn(Collections.emptyList());

        List<AccountDto> result = accountService.find(nonExistentIds);

        assertThat(result).isEmpty();
    }

    // === EDGE CASES ДЛЯ search ===

    @Test
    void shouldHandleEmptySearchResults() {
        when(accountRepository.findByQuery(anyString())).thenReturn(Collections.emptyList());

        List<AccountDto> result = accountService.search("nonexistent");

        assertThat(result).isEmpty();
    }

    // === EDGE CASES ДЛЯ getAccountStatus ===

    @Test
    void shouldThrowWhenGettingStatusOfNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountStatus(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    void shouldReturnCorrectStatus_ForDeletedAccount() {
        testAccountEntity.setIsDeleted(true);
        when(accountRepository.findById(testUserId)).thenReturn(Optional.of(testAccountEntity));

        AccountStatus status = accountService.getAccountStatus(testUserId);

        assertThat(status.isDeleted()).isTrue();
        assertThat(status.isBlocked()).isFalse();
        assertThat(status.isNotFound()).isFalse();
    }

    @Test
    void shouldReturnCorrectStatus_ForBlockedAccount() {
        testAccountEntity.setIsBlocked(true);
        when(accountRepository.findById(testUserId)).thenReturn(Optional.of(testAccountEntity));

        AccountStatus status = accountService.getAccountStatus(testUserId);

        assertThat(status.isDeleted()).isFalse();
        assertThat(status.isBlocked()).isTrue();
        assertThat(status.isNotFound()).isFalse();
    }

    // === EDGE CASES ДЛЯ getAccountIds ===

    @Test
    void shouldReturnEmptyList_WhenNoAccountsExist() {
        when(accountRepository.findAllIds()).thenReturn(Collections.emptyList());

        List<String> result = accountService.getAccountIds();

        assertThat(result).isEmpty();
    }

    // === EDGE CASES ДЛЯ getAll ===

    @Test
    void shouldReturnEmptyPage_WhenNoAccounts() {
        Page<AccountEntity> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        Page<AccountDto> result = accountService.getAll(0, 10);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }
}