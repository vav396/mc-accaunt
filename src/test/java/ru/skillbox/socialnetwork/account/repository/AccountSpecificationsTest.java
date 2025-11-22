package ru.skillbox.socialnetwork.account.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AccountSpecificationsTest {

    @Test
    void shouldCreateSpecificationWithIds() {
        // Given
        List<UUID> ids = List.of(UUID.randomUUID(), UUID.randomUUID());

        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIds(ids);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithIdsEmptyList() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIds(List.of());

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithIdsNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIds(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithFirstName() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withFirstName("John");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithFirstNameEmpty() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withFirstName("");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithIsBlocked() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIsBlocked(true);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithIsBlockedNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIsBlocked(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAgeFrom() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAgeFrom(18);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAgeFromNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAgeFrom(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAgeTo() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAgeTo(65);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAgeToNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAgeTo(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithBirthDateFrom() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withBirthDateFrom(LocalDate.of(1990, 1, 1));

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithBirthDateFromNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withBirthDateFrom(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithBirthDateTo() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withBirthDateTo(LocalDate.of(2000, 12, 31));

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithBirthDateToNull() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withBirthDateTo(null);

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithCity() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withCity("Moscow");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithCountry() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withCountry("Russia");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAuthor() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAuthor("john");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithAuthorEmpty() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withAuthor("");

        // Then
        assertThat(spec).isNotNull();
    }

    @Test
    void shouldCreateSpecificationWithIsDeleted() {
        // When
        Specification<AccountEntity> spec = AccountSpecifications.withIsDeleted(false);

        // Then
        assertThat(spec).isNotNull();
    }
}