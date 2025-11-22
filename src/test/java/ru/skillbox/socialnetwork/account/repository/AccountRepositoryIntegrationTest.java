package ru.skillbox.socialnetwork.account.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import ru.skillbox.socialnetwork.account.config.TestConfig;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@Import(TestConfig.class)
class AccountRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:15"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private AccountRepository accountRepository;

    private AccountEntity testAccount1;
    private AccountEntity testAccount2;
    private AccountEntity blockedAccount;
    private AccountEntity deletedAccount;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.liquibase.enabled", () -> false);
        registry.add("eureka.client.enabled", () -> false);
        registry.add("spring.cloud.discovery.enabled", () -> false);
    }

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();

        // Создаем тестовые данные
        testAccount1 = AccountEntity.builder()
                .id(UUID.randomUUID())
                .email("john.doe@example.com")
                .firstName("John")
                .lastName("Doe")
                .city("New York")
                .country("USA")
                .birthDate(LocalDate.of(1990, 5, 15))
                .isBlocked(false)
                .isDeleted(false)
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .build();

        testAccount2 = AccountEntity.builder()
                .id(UUID.randomUUID())
                .email("jane.smith@example.com")
                .firstName("Jane")
                .lastName("Smith")
                .city("London")
                .country("UK")
                .birthDate(LocalDate.of(1985, 8, 20))
                .isBlocked(false)
                .isDeleted(false)
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .build();

        blockedAccount = AccountEntity.builder()
                .id(UUID.randomUUID())
                .email("blocked@example.com")
                .firstName("Blocked")
                .lastName("User")
                .isBlocked(true)
                .isDeleted(false)
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .build();

        deletedAccount = AccountEntity.builder()
                .id(UUID.randomUUID())
                .email("deleted@example.com")
                .firstName("Deleted")
                .lastName("User")
                .isBlocked(false)
                .isDeleted(true)
                .regDate(LocalDateTime.now())
                .createdOn(LocalDateTime.now())
                .build();

        accountRepository.saveAll(Arrays.asList(testAccount1, testAccount2, blockedAccount, deletedAccount));
    }

    // === ТЕСТЫ БАЗОВЫХ МЕТОДОВ JPA ===

    @Test
    void shouldSaveAndFindAccountById() {
        Optional<AccountEntity> found = accountRepository.findById(testAccount1.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john.doe@example.com");
        assertThat(found.get().getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldFindAllAccounts() {
        List<AccountEntity> allAccounts = accountRepository.findAll();

        assertThat(allAccounts).hasSize(4);
        assertThat(allAccounts).extracting(AccountEntity::getEmail)
                .contains("john.doe@example.com", "jane.smith@example.com");
    }

    // === ТЕСТЫ КАСТОМНЫХ МЕТОДОВ ===

    @Test
    void shouldFindAccountByEmail() {
        Optional<AccountEntity> found = accountRepository.findByEmail("john.doe@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(testAccount1.getId());
        assertThat(found.get().getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldReturnEmpty_WhenEmailNotFound() {
        Optional<AccountEntity> found = accountRepository.findByEmail("nonexistent@example.com");

        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindAccountsByIds() {
        List<UUID> ids = Arrays.asList(testAccount1.getId(), testAccount2.getId());
        List<AccountEntity> found = accountRepository.findByIdIn(ids);

        assertThat(found).hasSize(2);
        assertThat(found).extracting(AccountEntity::getEmail)
                .contains("john.doe@example.com", "jane.smith@example.com");
    }

    @Test
    void shouldReturnEmptyList_WhenFindByIdsWithEmptyList() {
        List<AccountEntity> found = accountRepository.findByIdIn(Collections.emptyList());

        assertThat(found).isEmpty();
    }

    @Test
    void shouldReturnEmptyList_WhenFindByIdsWithNonExistentIds() {
        List<UUID> nonExistentIds = Arrays.asList(UUID.randomUUID(), UUID.randomUUID());
        List<AccountEntity> found = accountRepository.findByIdIn(nonExistentIds);

        assertThat(found).isEmpty();
    }

    // === ТЕСТЫ ПОИСКА ПО СТРОКЕ ===

    @Test
    void shouldFindByQuery_Email() {
        List<AccountEntity> found = accountRepository.findByQuery("john.doe");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldFindByQuery_FirstName() {
        List<AccountEntity> found = accountRepository.findByQuery("jane");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getFirstName()).isEqualTo("Jane");
    }

    @Test
    void shouldFindByQuery_LastName() {
        List<AccountEntity> found = accountRepository.findByQuery("doe");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getLastName()).isEqualTo("Doe");
    }

    @Test
    void shouldFindByQuery_City() {
        List<AccountEntity> found = accountRepository.findByQuery("london");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCity()).isEqualTo("London");
    }

    @Test
    void shouldFindByQuery_CaseInsensitive() {
        List<AccountEntity> found = accountRepository.findByQuery("JOHN");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldReturnEmptyList_WhenQueryNotFound() {
        List<AccountEntity> found = accountRepository.findByQuery("nonexistent");

        assertThat(found).isEmpty();
    }

    // === ТЕСТЫ СПЕЦИФИКАЦИЙ ===

    @Test
    void shouldFindWithSpecification_ByFirstName() {
        Specification<AccountEntity> spec = AccountSpecifications.withFirstName("John");
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldFindWithSpecification_ByLastName() {
        Specification<AccountEntity> spec = AccountSpecifications.withLastName("Smith");
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getLastName()).isEqualTo("Smith");
    }

    @Test
    void shouldFindWithSpecification_ByCity() {
        Specification<AccountEntity> spec = AccountSpecifications.withCity("New York");
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCity()).isEqualTo("New York");
    }

    @Test
    void shouldFindWithSpecification_ByCountry() {
        Specification<AccountEntity> spec = AccountSpecifications.withCountry("UK");
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCountry()).isEqualTo("UK");
    }

    @Test
    void shouldFindWithSpecification_ByIsBlocked() {
        Specification<AccountEntity> spec = AccountSpecifications.withIsBlocked(true);
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("blocked@example.com");
    }

    @Test
    void shouldFindWithSpecification_ByIsDeleted() {
        Specification<AccountEntity> spec = AccountSpecifications.withIsDeleted(true);
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("deleted@example.com");
    }

    @Test
    void shouldFindWithSpecification_ByAuthor() {
        Specification<AccountEntity> spec = AccountSpecifications.withAuthor("john");
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldFindWithSpecification_ByBirthDateRange() {
        Specification<AccountEntity> spec = AccountSpecifications.withBirthDateFrom(LocalDate.of(1988, 1, 1))
                .and(AccountSpecifications.withBirthDateTo(LocalDate.of(1992, 12, 31)));
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldFindWithSpecification_ByAgeRange() {
        Specification<AccountEntity> spec = AccountSpecifications.withAgeFrom(30)
                .and(AccountSpecifications.withAgeTo(40));
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(2);
        assertThat(found).extracting(AccountEntity::getFirstName)
                .contains("John", "Jane");
    }

    @Test
    void shouldFindWithSpecification_WithPagination() {
        Specification<AccountEntity> spec = AccountSpecifications.withIsBlocked(false)
                .and(AccountSpecifications.withIsDeleted(false));
        Pageable pageable = PageRequest.of(0, 1);
        Page<AccountEntity> found = accountRepository.findAll(spec, pageable);

        assertThat(found.getContent()).hasSize(1);
        assertThat(found.getTotalElements()).isEqualTo(2);
        assertThat(found.getTotalPages()).isEqualTo(2);
    }

    @Test
    void shouldFindWithSpecification_CombinedFilters() {
        Specification<AccountEntity> spec = AccountSpecifications.withFirstName("John")
                .and(AccountSpecifications.withCity("New York"))
                .and(AccountSpecifications.withIsBlocked(false));
        List<AccountEntity> found = accountRepository.findAll(spec);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("john.doe@example.com");
    }

    // === ТЕСТЫ ДЛЯ findAllIds ===

    @Test
    void shouldFindAllIds() {
        List<UUID> ids = accountRepository.findAllIds();

        assertThat(ids).hasSize(4);
        assertThat(ids).contains(testAccount1.getId(), testAccount2.getId(),
                blockedAccount.getId(), deletedAccount.getId());
    }

    // === ТЕСТЫ НА NULL/EMPTY ПАРАМЕТРЫ ===

    @Test
    void shouldHandleNullSpecification() {
        List<AccountEntity> found = accountRepository.findAll((Specification<AccountEntity>) null);

        assertThat(found).hasSize(4);
    }

    @Test
    void shouldHandleEmptyQuery() {
        List<AccountEntity> found = accountRepository.findByQuery("");

        assertThat(found).hasSize(4);
    }
}