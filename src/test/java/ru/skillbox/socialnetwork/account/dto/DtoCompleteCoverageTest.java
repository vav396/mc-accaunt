package ru.skillbox.socialnetwork.account.dto;

import org.junit.jupiter.api.Test;
import ru.skillbox.socialnetwork.account.dto.jwt.JwtValidationResponse;
import ru.skillbox.socialnetwork.account.dto.jwt.ValidateRequest;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DtoCompleteCoverageTest {

    // === PAGE ACCOUNT DTO TESTS ===

    @Test
    void shouldCreatePageAccountDtoWithAllParameters() {
        // Given
        List<AccountDto> content = Arrays.asList(new AccountDto(), new AccountDto());
        SortObject sort = new SortObject();
        PageableObject pageable = new PageableObject();

        // When
        PageAccountDto dto = new PageAccountDto(100, 10, 20, content, 0, sort, true, false, 2, pageable, false);

        // Then
        assertThat(dto.totalElements()).isEqualTo(100);
        assertThat(dto.totalPages()).isEqualTo(10);
        assertThat(dto.size()).isEqualTo(20);
        assertThat(dto.content()).isEqualTo(content);
        assertThat(dto.number()).isEqualTo(0);
        assertThat(dto.sort()).isEqualTo(sort);
        assertThat(dto.first()).isTrue();
        assertThat(dto.last()).isFalse();
        assertThat(dto.numberOfElements()).isEqualTo(2);
        assertThat(dto.pageable()).isEqualTo(pageable);
        assertThat(dto.empty()).isFalse();
    }

    @Test
    void shouldCreatePageAccountDtoWithEmptyContent() {
        // Given
        List<AccountDto> emptyContent = Arrays.asList();

        // When
        PageAccountDto dto = new PageAccountDto(0, 0, 10, emptyContent, 0, new SortObject(), true, true, 0, new PageableObject(), true);

        // Then
        assertThat(dto.totalElements()).isEqualTo(0);
        assertThat(dto.empty()).isTrue();
        assertThat(dto.content()).isEmpty();
    }

    // === SORT OBJECT TESTS ===

    @Test
    void shouldCreateSortObjectWithLombok() {
        // Given
        SortObject sort = new SortObject();

        // When
        sort.setEmpty(true);
        sort.setSorted(false);
        sort.setUnsorted(true);

        // Then
        assertThat(sort.getEmpty()).isTrue();
        assertThat(sort.getSorted()).isFalse();
        assertThat(sort.getUnsorted()).isTrue();
    }

    @Test
    void shouldTestSortObjectToString() {
        // Given
        SortObject sort = new SortObject();
        sort.setEmpty(true);
        sort.setSorted(false);

        // When
        String toString = sort.toString();

        // Then
        assertThat(toString).contains("empty=true");
        assertThat(toString).contains("sorted=false");
    }

    @Test
    void shouldTestSortObjectEqualsAndHashCode() {
        // Given
        SortObject sort1 = new SortObject();
        sort1.setEmpty(true);

        SortObject sort2 = new SortObject();
        sort2.setEmpty(true);

        // Then
        assertThat(sort1).isEqualTo(sort2);
        assertThat(sort1.hashCode()).isEqualTo(sort2.hashCode());
    }

    // === PAGEABLE OBJECT TESTS ===

    @Test
    void shouldCreatePageableObjectWithAllFields() {
        // Given
        PageableObject pageable = new PageableObject();
        SortObject sort = new SortObject();

        // When
        pageable.setOffset(100L);
        pageable.setSort(sort);
        pageable.setPageNumber(2);
        pageable.setPageSize(50);
        pageable.setPaged(true);
        pageable.setUnpaged(false);

        // Then
        assertThat(pageable.getOffset()).isEqualTo(100L);
        assertThat(pageable.getSort()).isEqualTo(sort);
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(50);
        assertThat(pageable.getPaged()).isTrue();
        assertThat(pageable.getUnpaged()).isFalse();
    }

    @Test
    void shouldTestPageableObjectToString() {
        // Given
        PageableObject pageable = new PageableObject();
        pageable.setPageNumber(1);
        pageable.setPageSize(10);

        // When
        String toString = pageable.toString();

        // Then
        assertThat(toString).contains("pageNumber=1");
        assertThat(toString).contains("pageSize=10");
    }

    // === CHANGED EMAIL EVENT TESTS ===

    @Test
    void shouldCreateChangedEmailEventWithConstructor() {
        // Given
        UUID id = UUID.randomUUID();

        // When
        ChangedEmailEvent event = new ChangedEmailEvent("password123", "new@example.com", id);

        // Then
        assertThat(event.getPassword()).isEqualTo("password123");
        assertThat(event.getNewEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isEqualTo(id);
    }

    @Test
    void shouldUpdateChangedEmailEventFields() {
        // Given
        ChangedEmailEvent event = new ChangedEmailEvent("old", "old@example.com", UUID.randomUUID());

        // When
        event.setPassword("newpassword");
        event.setNewEmail("new@example.com");
        UUID newId = UUID.randomUUID();
        event.setId(newId);

        // Then
        assertThat(event.getPassword()).isEqualTo("newpassword");
        assertThat(event.getNewEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isEqualTo(newId);
    }

    // === CHANGED PASSWORD EVENT TESTS ===

    @Test
    void shouldCreateChangedPasswordEventWithConstructor() {
        // Given
        UUID id = UUID.randomUUID();

        // When
        ChangedPasswordEvent event = new ChangedPasswordEvent("newpassword123", "test@example.com", id);

        // Then
        assertThat(event.getNewPassword()).isEqualTo("newpassword123");
        assertThat(event.getEmail()).isEqualTo("test@example.com");
        assertThat(event.getId()).isEqualTo(id);
    }

    @Test
    void shouldUpdateChangedPasswordEventFields() {
        // Given
        ChangedPasswordEvent event = new ChangedPasswordEvent("old", "old@example.com", UUID.randomUUID());

        // When
        event.setNewPassword("newpassword");
        event.setEmail("new@example.com");
        UUID newId = UUID.randomUUID();
        event.setId(newId);

        // Then
        assertThat(event.getNewPassword()).isEqualTo("newpassword");
        assertThat(event.getEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isEqualTo(newId);
    }

    // === JWT DTO TESTS ===

    @Test
    void shouldCreateJwtValidationResponseWithSetters() {
        // Given
        JwtValidationResponse response = new JwtValidationResponse();

        // When
        response.setValid(true);
        response.setUserId("user-123");

        // Then
        assertThat(response.isValid()).isTrue();
        assertThat(response.getUserId()).isEqualTo("user-123");
    }

    @Test
    void shouldCreateJwtValidationResponseWithConstructor() {
        // When
        JwtValidationResponse response = new JwtValidationResponse(false, "user-456");

        // Then
        assertThat(response.isValid()).isFalse();
        assertThat(response.getUserId()).isEqualTo("user-456");
    }

    @Test
    void shouldTestJwtValidationResponseToString() {
        // Given
        JwtValidationResponse response = new JwtValidationResponse(true, "user-123");

        // When
        String toString = response.toString();

        // Then
        assertThat(toString).contains("valid=true");
        assertThat(toString).contains("userId=user-123");
    }

    @Test
    void shouldCreateValidateRequest() {
        // Given
        ValidateRequest request = new ValidateRequest();

        // When
        request.setToken("jwt-token-123");

        // Then
        assertThat(request.getToken()).isEqualTo("jwt-token-123");
    }

    @Test
    void shouldTestValidateRequestToString() {
        // Given
        ValidateRequest request = new ValidateRequest();
        request.setToken("test-token");

        // When
        String toString = request.toString();

        // Then
        assertThat(toString).contains("token=test-token");
    }
}