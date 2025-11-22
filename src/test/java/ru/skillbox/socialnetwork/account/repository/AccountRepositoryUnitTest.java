package ru.skillbox.socialnetwork.account.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountRepositoryUnitTest {

    @Mock
    private AccountRepository accountRepository;

    @Test
    void shouldFindByEmail() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity account = AccountEntity.builder()
                .id(id)
                .email("test@example.com")
                .build();

        when(accountRepository.findByEmail("test@example.com")).thenReturn(Optional.of(account));

        // When
        Optional<AccountEntity> result = accountRepository.findByEmail("test@example.com");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(id);
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        // Given
        when(accountRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When
        Optional<AccountEntity> result = accountRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindByIds() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<AccountEntity> accounts = List.of(
                AccountEntity.builder().id(id1).email("test1@example.com").build(),
                AccountEntity.builder().id(id2).email("test2@example.com").build()
        );

        when(accountRepository.findByIdIn(List.of(id1, id2))).thenReturn(accounts);

        // When
        List<AccountEntity> result = accountRepository.findByIdIn(List.of(id1, id2));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(AccountEntity::getId).containsExactly(id1, id2);
        assertThat(result).extracting(AccountEntity::getEmail)
                .containsExactly("test1@example.com", "test2@example.com");
    }

    @Test
    void shouldReturnEmptyListWhenIdsNotFound() {

        // When
        List<AccountEntity> result = accountRepository.findByIdIn(List.of(UUID.randomUUID()));

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllIds() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<UUID> ids = List.of(id1, id2);

        when(accountRepository.findAllIds()).thenReturn(ids);

        // When
        List<UUID> result = accountRepository.findAllIds();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(id1, id2);
    }

    @Test
    void shouldReturnEmptyListWhenNoAccounts() {
        // Given
        when(accountRepository.findAllIds()).thenReturn(List.of());

        // When
        List<UUID> result = accountRepository.findAllIds();

        // Then
        assertThat(result).isEmpty();
    }
}