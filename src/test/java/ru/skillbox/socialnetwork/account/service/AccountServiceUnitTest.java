package ru.skillbox.socialnetwork.account.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.authentication.events.NewUserRegisteredEvent;
import ru.skillbox.socialnetwork.account.authentication.entities.user.RoleType;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AccountServiceUnitTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Mock
    private AccountValidator accountValidator;

    @InjectMocks
    private AccountService accountService;

    private UUID testId;
    private AccountDto accountDto;
    private AccountEntity accountEntity;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testId = UUID.randomUUID();

        accountDto = new AccountDto();
        accountDto.setId(testId);
        accountDto.setEmail("test@example.com");
        accountDto.setFirstName("John");
        accountDto.setLastName("Doe");
        accountDto.setBirthDate(null);
        accountDto.setRegDate(LocalDateTime.now());
        accountDto.setIsBlocked(false);
        accountDto.setIsDeleted(false);

        accountEntity = AccountEntity.builder()
                .id(testId)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .isBlocked(false)
                .isDeleted(false)
                .build();
    }

    @Test
    void shouldCreateAccountFromEvent_NewUser() {
        Set<RoleType> roles = Collections.singleton(RoleType.ROLE_USER);

        NewUserRegisteredEvent event = new NewUserRegisteredEvent(
                testId,
                "test@example.com",
                "John",
                "Doe",
                null,
                roles
        );

        when(accountRepository.findByEmail(event.getEmail())).thenReturn(Optional.empty());
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        accountService.createAccountFromEvent(event);

        verify(accountRepository).findByEmail("test@example.com");
        verify(accountRepository).save(argThat(entity ->
                entity.getId().equals(testId) &&
                        entity.getEmail().equals("test@example.com") &&
                        !entity.getIsBlocked() &&
                        !entity.getIsDeleted()
        ));
    }

    @Test
    void shouldNotCreateAccountFromEvent_IfAlreadyExists() {
        Set<RoleType> roles = Collections.singleton(RoleType.ROLE_USER);

        NewUserRegisteredEvent event = new NewUserRegisteredEvent(
                testId,
                "test@example.com",
                "John",
                "Doe",
                null,
                roles
        );

        when(accountRepository.findByEmail(event.getEmail())).thenReturn(Optional.of(accountEntity));

        accountService.createAccountFromEvent(event);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void shouldGetAccountById_Success() {
        when(accountRepository.findById(testId)).thenReturn(Optional.of(accountEntity));

        AccountDto result = accountService.getAccountById(testId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getFirstName()).isEqualTo("John");
        verify(accountRepository).findById(testId);
    }

    @Test
    void shouldThrowWhenGetAccountById_NotFound() {
        when(accountRepository.findById(testId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountById(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Account not found");
    }

    @Test
    void shouldCreateAccount_ValidData() {
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> {
            AccountEntity saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(UUID.randomUUID());
            }
            return saved;
        });

        AccountDto result = accountService.createAccount(accountDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        verify(accountRepository).save(any(AccountEntity.class));
    }

    @Test
    void shouldUpdateAccount_Success() {
        when(accountRepository.findById(testId)).thenReturn(Optional.of(accountEntity));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = accountService.updateCurrentAccount(testId, accountDto);

        assertThat(result.getFirstName()).isEqualTo("John");
        verify(accountRepository).save(argThat(e -> e.getUpdatedOn() != null));
    }

    @Test
    void shouldDeleteAccount_MarksAsDeleted() {
        when(accountRepository.findById(testId)).thenReturn(Optional.of(accountEntity));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        accountService.deleteAccount(testId);

        verify(accountRepository).save(argThat(entity ->
                Boolean.TRUE.equals(entity.getIsDeleted()) &&
                        entity.getId().equals(testId)
        ));
    }

    @Test
    void shouldBlockAccount_Success() {
        when(accountRepository.findById(testId)).thenReturn(Optional.of(accountEntity));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        accountService.blockAccount(testId);

        verify(accountRepository).save(argThat(entity ->
                Boolean.TRUE.equals(entity.getIsBlocked()) &&
                        entity.getId().equals(testId)
        ));
    }

    @Test
    void shouldSearchByFilter_WithFirstName() {
        Pageable pageable = PageRequest.of(0, 10);

        AccountByFilterDto filterDto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("John");
        filterDto.setAccountSearchDto(searchDto);
        filterDto.setPageNumber(0);
        filterDto.setPageSize(10);

        List<AccountEntity> entities = Collections.singletonList(accountEntity);
        Page<AccountEntity> page = new PageImpl<>(entities, pageable, 1);

        // Мокаем вызов с любым Specification
        when(accountRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<AccountDto> result = accountService.searchByFilter(filterDto);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("John");

        verify(accountRepository).findAll(any(Specification.class), eq(pageable));
    }
}