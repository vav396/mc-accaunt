package ru.skillbox.socialnetwork.account.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceRemainingMethodsTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountValidator accountValidator;

    @InjectMocks
    private AccountService accountService;


    @Test
    void shouldHandleEmptyStringInSearchMethod() {
        // Given
        when(accountRepository.findByQuery("%%")).thenReturn(Collections.emptyList());

        // When
        List<AccountDto> result = accountService.search("");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleFindWithNullIds() {
        // When
        List<AccountDto> result = accountService.find(null);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleGetAccountIdsWhenRepositoryReturnsEmpty() {
        // Given
        when(accountRepository.findAllIds()).thenReturn(Collections.emptyList());

        // When
        List<String> result = accountService.getAccountIds();

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleBlockAccountThatIsAlreadyBlocked() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity entity = AccountEntity.builder()
                .id(id)
                .isBlocked(true)
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(entity));
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(entity);

        // When
        accountService.blockAccount(id);

        // Then - должен сохранить даже если уже заблокирован
        verify(accountRepository).save(argThat(e -> e.getIsBlocked()));
    }

    @Test
    void shouldHandleUnblockAccountThatIsAlreadyUnblocked() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity entity = AccountEntity.builder()
                .id(id)
                .isBlocked(false)
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(entity));
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(entity);

        // When
        accountService.unblockAccount(id);

        // Then - должен сохранить даже если уже разблокирован
        verify(accountRepository).save(argThat(e -> !e.getIsBlocked()));
    }

    @Test
    void shouldHandleDeleteAccountThatIsAlreadyDeleted() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity entity = AccountEntity.builder()
                .id(id)
                .isDeleted(true)
                .build();

        when(accountRepository.findById(id)).thenReturn(Optional.of(entity));
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(entity);

        // When
        accountService.deleteAccount(id);

        // Then - должен сохранить даже если уже удален
        verify(accountRepository).save(argThat(e -> e.getIsDeleted()));
    }

    @Test
    void shouldHandleGetAccountsByIdsWithPartialMatching() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<UUID> requestedIds = Arrays.asList(id1, id2);

        // Репозиторий возвращает только один аккаунт из двух запрошенных
        AccountEntity entity1 = AccountEntity.builder().id(id1).email("test1@example.com").build();
        when(accountRepository.findByIdIn(requestedIds)).thenReturn(Collections.singletonList(entity1));

        // When
        Page<AccountDto> result = accountService.getAccountsByIds(requestedIds, PageRequest.of(0, 10));

        // Then - должен вернуть только найденные аккаунты
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(id1);
    }


    @Test
    void shouldHandleUpdateAccountWithPartialData() {
        // Given
        UUID id = UUID.randomUUID();
        AccountEntity existing = AccountEntity.builder()
                .id(id)
                .email("old@example.com")
                .firstName("Old")
                .lastName("Name")
                .city("OldCity")
                .build();

        AccountDto updateDto = new AccountDto();
        updateDto.setCity("NewCity"); // Только одно поле обновляем

        when(accountRepository.findById(id)).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        AccountDto result = accountService.updateCurrentAccount(id, updateDto);

        // Then - остальные поля должны остаться прежними
        assertThat(result.getCity()).isEqualTo("NewCity");
        assertThat(result.getFirstName()).isEqualTo("Old"); // Не изменилось
        assertThat(result.getEmail()).isEqualTo("old@example.com"); // Не изменилось
    }
}