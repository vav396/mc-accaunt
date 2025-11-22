package ru.skillbox.socialnetwork.account.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import ru.skillbox.socialnetwork.account.client.AuthClient;
import ru.skillbox.socialnetwork.account.dto.*;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;
import ru.skillbox.socialnetwork.account.exception.ValidationException;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceIntegrationTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AuthClient authClient;

    @Mock
    private AccountValidator accountValidator;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    // === ТЕСТЫ ДЛЯ ПОЛНОГО МАППИНГА DTO <-> ENTITY ===

    @Test
    void shouldMapThroughPublicGetMethod() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        LocalDate birthDate = LocalDate.of(1990, 5, 15);

        AccountEntity entity = AccountEntity.builder()
                .id(id)
                .email("test@example.com")
                .phone("+1234567890")
                .photo("photo.jpg")
                .about("About me")
                .city("Moscow")
                .country("Russia")
                .firstName("John")
                .lastName("Doe")
                .birthDate(birthDate)
                .regDate(now)
                .lastOnlineTime(now)
                .isOnline(true)
                .isBlocked(false)
                .isDeleted(false)
                .photoName("avatar.jpg")
                .createdOn(now)
                .updatedOn(now)
                .emojiStatus("😊")
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(entity));

        // When
        AccountDto dto = accountService.getAccountById(id);

        // Then
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
        assertThat(dto.getPhone()).isEqualTo("+1234567890");
        assertThat(dto.getPhoto()).isEqualTo("photo.jpg");
        assertThat(dto.getAbout()).isEqualTo("About me");
        assertThat(dto.getCity()).isEqualTo("Moscow");
        assertThat(dto.getCountry()).isEqualTo("Russia");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getBirthDate()).isEqualTo(birthDate);
        assertThat(dto.getRegDate()).isEqualTo(now);
        assertThat(dto.getLastOnlineTime()).isEqualTo(now);
        assertThat(dto.getIsOnline()).isTrue();
        assertThat(dto.getIsBlocked()).isFalse();
        assertThat(dto.getIsDeleted()).isFalse();
        assertThat(dto.getPhotoName()).isEqualTo("avatar.jpg");
        assertThat(dto.getCreatedOn()).isEqualTo(now);
        assertThat(dto.getUpdatedOn()).isEqualTo(now);
        assertThat(dto.getEmojiStatus()).isEqualTo("😊");
    }

    @Test
    void shouldUpdateEntityThroughPublicMethod() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        LocalDate birthDate = LocalDate.of(1990, 5, 15);

        AccountDto dto = new AccountDto();
        dto.setEmail("updated@example.com");
        dto.setPhone("+0987654321");
        dto.setPhoto("new-photo.jpg");
        dto.setAbout("New about me");
        dto.setCity("SPb");
        dto.setCountry("USA");
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setBirthDate(birthDate);
        dto.setLastOnlineTime(now);
        dto.setIsOnline(false);
        dto.setIsBlocked(true);
        dto.setIsDeleted(false);
        dto.setPhotoName("new-avatar.jpg");
        dto.setEmojiStatus("🎉");

        AccountEntity existingEntity = AccountEntity.builder()
                .id(id)
                .email("old@example.com")
                .phone("+1234567890")
                .photo("old-photo.jpg")
                .about("Old about")
                .city("Moscow")
                .country("Russia")
                .firstName("John")
                .lastName("Doe")
                .birthDate(LocalDate.of(1980, 1, 1))
                .lastOnlineTime(LocalDateTime.now().minusDays(1))
                .isOnline(true)
                .isBlocked(false)
                .isDeleted(false)
                .photoName("old-avatar.jpg")
                .emojiStatus("😊")
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        AccountDto result = accountService.updateCurrentAccount(id, dto);

        // Then
        assertThat(result.getEmail()).isEqualTo("updated@example.com");
        assertThat(result.getPhone()).isEqualTo("+0987654321");
        assertThat(result.getPhoto()).isEqualTo("new-photo.jpg");
        assertThat(result.getAbout()).isEqualTo("New about me");
        assertThat(result.getCity()).isEqualTo("SPb");
        assertThat(result.getCountry()).isEqualTo("USA");
        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getLastName()).isEqualTo("Smith");
        assertThat(result.getBirthDate()).isEqualTo(birthDate);
        assertThat(result.getLastOnlineTime()).isEqualTo(now);
        assertThat(result.getIsOnline()).isFalse();
        assertThat(result.getIsBlocked()).isTrue();
        assertThat(result.getIsDeleted()).isFalse();
        assertThat(result.getPhotoName()).isEqualTo("new-avatar.jpg");
        assertThat(result.getEmojiStatus()).isEqualTo("🎉");
    }

    // === ТЕСТЫ ДЛЯ AccountValidator ИНТЕГРАЦИЯ ===

    @Test
    void shouldCallValidatorWhenCreatingAccount() {
        // Given
        AccountDto dto = new AccountDto();
        dto.setEmail("test@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");

        AccountEntity savedEntity = AccountEntity.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        when(accountRepository.save(any(AccountEntity.class))).thenReturn(savedEntity);

        // When
        accountService.createAccount(dto);

        // Then
        verify(accountValidator, times(1)).validateCreate(dto);
    }

    @Test
    void shouldCallValidatorWhenUpdatingAccount() {
        // Given
        UUID id = UUID.randomUUID();
        AccountDto dto = new AccountDto();
        dto.setEmail("updated@example.com");
        dto.setFirstName("Updated");

        AccountEntity existingEntity = AccountEntity.builder()
                .id(id)
                .email("old@example.com")
                .firstName("Old")
                .lastName("Name")
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(existingEntity);

        // When
        accountService.updateCurrentAccount(id, dto);

        // Then
        verify(accountValidator, times(1)).validateUpdate(dto, "old@example.com");
    }

    @Test
    void shouldThrowWhenValidatorFailsOnCreate() {
        // Given
        AccountDto dto = new AccountDto();
        dto.setEmail("invalid-email");

        doThrow(new ValidationException("Invalid email", "email", "EMAIL_INVALID"))
                .when(accountValidator).validateCreate(dto);

        // When & Then
        assertThatThrownBy(() -> accountService.createAccount(dto))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Invalid email");

        verify(accountRepository, never()).save(any());
    }

    // === ТЕСТЫ ДЛЯ ПОЛНОГО ПОКРЫТИЯ ВСЕХ МЕТОДОВ ===

    @Test
    void shouldGetAllAccountsWithPagination() {
        // Given
        List<AccountEntity> entities = Arrays.asList(
                AccountEntity.builder().id(UUID.randomUUID()).email("test1@example.com").build(),
                AccountEntity.builder().id(UUID.randomUUID()).email("test2@example.com").build()
        );

        Page<AccountEntity> page = new PageImpl<>(entities);
        when(accountRepository.findAll(any(Pageable.class))).thenReturn(page);

        // When
        Page<AccountDto> result = accountService.getAll(0, 10);

        // Then
        assertThat(result.getContent()).hasSize(2);
        verify(accountRepository).findAll(PageRequest.of(0, 10));
    }

    @Test
    void shouldFindAccountsByIds() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<UUID> ids = Arrays.asList(id1, id2);

        List<AccountEntity> entities = Arrays.asList(
                AccountEntity.builder().id(id1).email("test1@example.com").build(),
                AccountEntity.builder().id(id2).email("test2@example.com").build()
        );

        when(accountRepository.findAllById(ids)).thenReturn(entities);

        // When
        List<AccountDto> result = accountService.find(ids);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(id1);
        assertThat(result.get(1).getId()).isEqualTo(id2);
    }

    @Test
    void shouldSearchAccountsByQuery() {
        // Given
        String query = "john";
        List<AccountEntity> entities = Arrays.asList(
                AccountEntity.builder().id(UUID.randomUUID()).firstName("John").build()
        );

        when(accountRepository.findByQuery("%" + query.toLowerCase() + "%")).thenReturn(entities);

        // When
        List<AccountDto> result = accountService.search(query);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldGetAllAccountIds() {
        // Given
        List<UUID> ids = Arrays.asList(UUID.randomUUID(), UUID.randomUUID());
        when(accountRepository.findAllIds()).thenReturn(ids);

        // When
        List<String> result = accountService.getAccountIds();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isEqualTo(ids.get(0).toString());
        assertThat(result.get(1)).isEqualTo(ids.get(1).toString());
    }

    @Test
    void shouldUnblockAccountSuccessfully() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity entity = AccountEntity.builder()
                .id(id)
                .isBlocked(true)
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(entity));
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(entity);

        // When
        accountService.unblockAccount(id);

        // Then
        verify(accountRepository).save(argThat(e ->
                e.getId().equals(id) && !e.getIsBlocked()
        ));
    }
}