package ru.skillbox.socialnetwork.account.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DtoCoverageTest {

    @Test
    void shouldCreateAndAccessAccountSearchDto() {
        // Given
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        AccountSearchDto dto = new AccountSearchDto();

        // When
        dto.setIds(Arrays.asList(id1, id2));
        dto.setAuthor("author123");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setBirthDateFrom(LocalDate.of(1990, 1, 1));
        dto.setBirthDateTo(LocalDate.of(2000, 12, 31));
        dto.setCity("Moscow");
        dto.setCountry("Russia");
        dto.setIsBlocked(false);
        dto.setIsDeleted(true);
        dto.setAgeFrom(18);
        dto.setAgeTo(65);

        // Then
        assertThat(dto.getIds()).containsExactly(id1, id2);
        assertThat(dto.getAuthor()).isEqualTo("author123");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getBirthDateFrom()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(dto.getBirthDateTo()).isEqualTo(LocalDate.of(2000, 12, 31));
        assertThat(dto.getCity()).isEqualTo("Moscow");
        assertThat(dto.getCountry()).isEqualTo("Russia");
        assertThat(dto.getIsBlocked()).isFalse();
        assertThat(dto.getIsDeleted()).isTrue();
        assertThat(dto.getAgeFrom()).isEqualTo(18);
        assertThat(dto.getAgeTo()).isEqualTo(65);
    }

    @Test
    void shouldCreateAndAccessAccountByFilterDto() {
        // Given
        AccountByFilterDto dto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("Test");

        // When
        dto.setAccountSearchDto(searchDto);
        dto.setPageSize(20);
        dto.setPageNumber(1);

        // Then
        assertThat(dto.getAccountSearchDto()).isEqualTo(searchDto);
        assertThat(dto.getAccountSearchDto().getFirstName()).isEqualTo("Test");
        assertThat(dto.getPageSize()).isEqualTo(20);
        assertThat(dto.getPageNumber()).isEqualTo(1);
    }

    @Test
    void shouldHandleNullValuesInAccountSearchDto() {
        // Given
        AccountSearchDto dto = new AccountSearchDto();

        // When & Then - все поля должны быть null по умолчанию
        assertThat(dto.getIds()).isNull();
        assertThat(dto.getAuthor()).isNull();
        assertThat(dto.getFirstName()).isNull();
        assertThat(dto.getLastName()).isNull();
        assertThat(dto.getBirthDateFrom()).isNull();
        assertThat(dto.getBirthDateTo()).isNull();
        assertThat(dto.getCity()).isNull();
        assertThat(dto.getCountry()).isNull();
        assertThat(dto.getIsBlocked()).isNull();
        assertThat(dto.getIsDeleted()).isNull();
        assertThat(dto.getAgeFrom()).isNull();
        assertThat(dto.getAgeTo()).isNull();
    }

    @Test
    void shouldHandleNullValuesInAccountByFilterDto() {
        // Given
        AccountByFilterDto dto = new AccountByFilterDto();

        // When & Then - все поля должны быть null по умолчанию
        assertThat(dto.getAccountSearchDto()).isNull();
        assertThat(dto.getPageSize()).isNull();
        assertThat(dto.getPageNumber()).isNull();
    }
}