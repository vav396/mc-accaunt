package ru.skillbox.socialnetwork.account.dto;

import org.junit.jupiter.api.Test;
import ru.skillbox.socialnetwork.account.dto.jwt.JwtValidationResponse;
import ru.skillbox.socialnetwork.account.dto.jwt.ValidateRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DtoTest {

    // === ACCOUNT DTO TESTS ===

    @Test
    void shouldCreateAndAccessAccountDto() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        LocalDate birthDate = LocalDate.of(1990, 5, 15);

        AccountDto dto = new AccountDto();
        dto.setId(id);
        dto.setEmail("test@example.com");
        dto.setPhone("+1234567890");
        dto.setPhoto("photo.jpg");
        dto.setAbout("About me");
        dto.setCity("New York");
        dto.setCountry("USA");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setBirthDate(birthDate);
        dto.setRegDate(now);
        dto.setLastOnlineTime(now);
        dto.setIsOnline(true);
        dto.setIsBlocked(false);
        dto.setIsDeleted(false);
        dto.setPhotoName("profile.jpg");
        dto.setCreatedOn(now);
        dto.setUpdatedOn(now);
        dto.setEmojiStatus("😊");

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
        assertThat(dto.getPhone()).isEqualTo("+1234567890");
        assertThat(dto.getPhoto()).isEqualTo("photo.jpg");
        assertThat(dto.getAbout()).isEqualTo("About me");
        assertThat(dto.getCity()).isEqualTo("New York");
        assertThat(dto.getCountry()).isEqualTo("USA");
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getBirthDate()).isEqualTo(birthDate);
        assertThat(dto.getRegDate()).isEqualTo(now);
        assertThat(dto.getLastOnlineTime()).isEqualTo(now);
        assertThat(dto.getIsOnline()).isTrue();
        assertThat(dto.getIsBlocked()).isFalse();
        assertThat(dto.getIsDeleted()).isFalse();
        assertThat(dto.getPhotoName()).isEqualTo("profile.jpg");
        assertThat(dto.getCreatedOn()).isEqualTo(now);
        assertThat(dto.getUpdatedOn()).isEqualTo(now);
        assertThat(dto.getEmojiStatus()).isEqualTo("😊");
    }

    @Test
    void shouldHandleNullValuesInAccountDto() {
        AccountDto dto = new AccountDto();

        assertThat(dto.getId()).isNull();
        assertThat(dto.getEmail()).isNull();
        assertThat(dto.getPhone()).isNull();
        assertThat(dto.getPhoto()).isNull();
        assertThat(dto.getAbout()).isNull();
        assertThat(dto.getCity()).isNull();
        assertThat(dto.getCountry()).isNull();
        assertThat(dto.getFirstName()).isNull();
        assertThat(dto.getLastName()).isNull();
        assertThat(dto.getBirthDate()).isNull();
        assertThat(dto.getRegDate()).isNull();
        assertThat(dto.getLastOnlineTime()).isNull();
        assertThat(dto.getIsOnline()).isNull();
        assertThat(dto.getIsBlocked()).isNull();
        assertThat(dto.getIsDeleted()).isNull();
        assertThat(dto.getPhotoName()).isNull();
        assertThat(dto.getCreatedOn()).isNull();
        assertThat(dto.getUpdatedOn()).isNull();
        assertThat(dto.getEmojiStatus()).isNull();
    }

    // === ACCOUNT BY FILTER DTO TESTS ===

    @Test
    void shouldCreateAndAccessAccountByFilterDto() {
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("John");

        AccountByFilterDto filterDto = new AccountByFilterDto();
        filterDto.setAccountSearchDto(searchDto);
        filterDto.setPageSize(10);
        filterDto.setPageNumber(0);

        assertThat(filterDto.getAccountSearchDto()).isEqualTo(searchDto);
        assertThat(filterDto.getPageSize()).isEqualTo(10);
        assertThat(filterDto.getPageNumber()).isEqualTo(0);
    }

    @Test
    void shouldHandleNullValuesInAccountByFilterDto() {
        AccountByFilterDto filterDto = new AccountByFilterDto();

        assertThat(filterDto.getAccountSearchDto()).isNull();
        assertThat(filterDto.getPageSize()).isNull();
        assertThat(filterDto.getPageNumber()).isNull();
    }

    // === ACCOUNT SEARCH DTO TESTS ===

    @Test
    void shouldCreateAndAccessAccountSearchDto() {
        List<UUID> ids = Arrays.asList(UUID.randomUUID(), UUID.randomUUID());
        LocalDate fromDate = LocalDate.of(1990, 1, 1);
        LocalDate toDate = LocalDate.of(2000, 1, 1);

        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setIds(ids);
        searchDto.setAuthor("John Doe");
        searchDto.setFirstName("John");
        searchDto.setLastName("Doe");
        searchDto.setBirthDateFrom(fromDate);
        searchDto.setBirthDateTo(toDate);
        searchDto.setCity("New York");
        searchDto.setCountry("USA");
        searchDto.setIsBlocked(false);
        searchDto.setIsDeleted(false);
        searchDto.setAgeFrom(20);
        searchDto.setAgeTo(40);

        assertThat(searchDto.getIds()).isEqualTo(ids);
        assertThat(searchDto.getAuthor()).isEqualTo("John Doe");
        assertThat(searchDto.getFirstName()).isEqualTo("John");
        assertThat(searchDto.getLastName()).isEqualTo("Doe");
        assertThat(searchDto.getBirthDateFrom()).isEqualTo(fromDate);
        assertThat(searchDto.getBirthDateTo()).isEqualTo(toDate);
        assertThat(searchDto.getCity()).isEqualTo("New York");
        assertThat(searchDto.getCountry()).isEqualTo("USA");
        assertThat(searchDto.getIsBlocked()).isFalse();
        assertThat(searchDto.getIsDeleted()).isFalse();
        assertThat(searchDto.getAgeFrom()).isEqualTo(20);
        assertThat(searchDto.getAgeTo()).isEqualTo(40);
    }

    @Test
    void shouldHandleNullValuesInAccountSearchDto() {
        AccountSearchDto searchDto = new AccountSearchDto();

        assertThat(searchDto.getIds()).isNull();
        assertThat(searchDto.getAuthor()).isNull();
        assertThat(searchDto.getFirstName()).isNull();
        assertThat(searchDto.getLastName()).isNull();
        assertThat(searchDto.getBirthDateFrom()).isNull();
        assertThat(searchDto.getBirthDateTo()).isNull();
        assertThat(searchDto.getCity()).isNull();
        assertThat(searchDto.getCountry()).isNull();
        assertThat(searchDto.getIsBlocked()).isNull();
        assertThat(searchDto.getIsDeleted()).isNull();
        assertThat(searchDto.getAgeFrom()).isNull();
        assertThat(searchDto.getAgeTo()).isNull();
    }

    // === PAGE ACCOUNT DTO TESTS ===

    @Test
    void shouldCreateAndAccessPageAccountDto() {
        List<AccountDto> content = Arrays.asList(new AccountDto(), new AccountDto());
        SortObject sort = new SortObject();
        PageableObject pageable = new PageableObject();

        PageAccountDto pageDto = new PageAccountDto(
                100, 10, 20, content, 0, sort, true, false, 2, pageable, false
        );

        assertThat(pageDto.totalElements()).isEqualTo(100);
        assertThat(pageDto.totalPages()).isEqualTo(10);
        assertThat(pageDto.size()).isEqualTo(20);
        assertThat(pageDto.content()).isEqualTo(content);
        assertThat(pageDto.number()).isEqualTo(0);
        assertThat(pageDto.sort()).isEqualTo(sort);
        assertThat(pageDto.first()).isTrue();
        assertThat(pageDto.last()).isFalse();
        assertThat(pageDto.numberOfElements()).isEqualTo(2);
        assertThat(pageDto.pageable()).isEqualTo(pageable);
        assertThat(pageDto.empty()).isFalse();
    }

    // === SORT OBJECT TESTS ===

    @Test
    void shouldCreateAndAccessSortObject() {
        SortObject sort = new SortObject();
        sort.setEmpty(true);
        sort.setSorted(false);
        sort.setUnsorted(true);

        assertThat(sort.getEmpty()).isTrue();
        assertThat(sort.getSorted()).isFalse();
        assertThat(sort.getUnsorted()).isTrue();
    }

    @Test
    void shouldHandleNullValuesInSortObject() {
        SortObject sort = new SortObject();

        assertThat(sort.getEmpty()).isNull();
        assertThat(sort.getSorted()).isNull();
        assertThat(sort.getUnsorted()).isNull();
    }

    // === PAGEABLE OBJECT TESTS ===

    @Test
    void shouldCreateAndAccessPageableObject() {
        SortObject sort = new SortObject();
        sort.setSorted(true);

        PageableObject pageable = new PageableObject();
        pageable.setOffset(0L);
        pageable.setSort(sort);
        pageable.setPageNumber(0);
        pageable.setPageSize(10);
        pageable.setPaged(true);
        pageable.setUnpaged(false);

        assertThat(pageable.getOffset()).isEqualTo(0L);
        assertThat(pageable.getSort()).isEqualTo(sort);
        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getPaged()).isTrue();
        assertThat(pageable.getUnpaged()).isFalse();
    }

    @Test
    void shouldHandleNullValuesInPageableObject() {
        PageableObject pageable = new PageableObject();

        assertThat(pageable.getOffset()).isNull();
        assertThat(pageable.getSort()).isNull();
        assertThat(pageable.getPageNumber()).isNull();
        assertThat(pageable.getPageSize()).isNull();
        assertThat(pageable.getPaged()).isNull();
        assertThat(pageable.getUnpaged()).isNull();
    }

    // === CHANGED EMAIL EVENT TESTS ===

    @Test
    void shouldCreateAndAccessChangedEmailEvent() {
        UUID id = UUID.randomUUID();
        ChangedEmailEvent event = new ChangedEmailEvent("password123", "new@example.com", id);

        assertThat(event.getPassword()).isEqualTo("password123");
        assertThat(event.getNewEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isEqualTo(id);
    }

    @Test
    void shouldUpdateChangedEmailEvent() {
        UUID id = UUID.randomUUID();
        ChangedEmailEvent event = new ChangedEmailEvent("old", "old@example.com", id);

        event.setPassword("newpassword");
        event.setNewEmail("new@example.com");
        event.setId(UUID.randomUUID());

        assertThat(event.getPassword()).isEqualTo("newpassword");
        assertThat(event.getNewEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isNotEqualTo(id);
    }

    // === CHANGED PASSWORD EVENT TESTS ===

    @Test
    void shouldCreateAndAccessChangedPasswordEvent() {
        UUID id = UUID.randomUUID();
        ChangedPasswordEvent event = new ChangedPasswordEvent("newpassword123", "test@example.com", id);

        assertThat(event.getNewPassword()).isEqualTo("newpassword123");
        assertThat(event.getEmail()).isEqualTo("test@example.com");
        assertThat(event.getId()).isEqualTo(id);
    }

    @Test
    void shouldUpdateChangedPasswordEvent() {
        UUID id = UUID.randomUUID();
        ChangedPasswordEvent event = new ChangedPasswordEvent("old", "old@example.com", id);

        event.setNewPassword("newpassword");
        event.setEmail("new@example.com");
        event.setId(UUID.randomUUID());

        assertThat(event.getNewPassword()).isEqualTo("newpassword");
        assertThat(event.getEmail()).isEqualTo("new@example.com");
        assertThat(event.getId()).isNotEqualTo(id);
    }

    // === ACCOUNT STATUS TESTS ===

    @Test
    void shouldCreateAccountStatusRecord() {
        UUID id = UUID.randomUUID();
        AccountStatus status = new AccountStatus(id, true, false, false);

        assertThat(status.id()).isEqualTo(id);
        assertThat(status.isDeleted()).isTrue();
        assertThat(status.isBlocked()).isFalse();
        assertThat(status.isNotFound()).isFalse();
    }

    @Test
    void shouldCreateAccountStatusWithDifferentValues() {
        UUID id = UUID.randomUUID();

        AccountStatus blocked = new AccountStatus(id, false, true, false);
        AccountStatus notFound = new AccountStatus(id, false, false, true);
        AccountStatus active = new AccountStatus(id, false, false, false);

        assertThat(blocked.isBlocked()).isTrue();
        assertThat(notFound.isNotFound()).isTrue();
        assertThat(active.isDeleted()).isFalse();
        assertThat(active.isBlocked()).isFalse();
        assertThat(active.isNotFound()).isFalse();
    }

    @Test
    void shouldHaveEqualsAndHashCodeForAccountStatus() {
        UUID id = UUID.randomUUID();
        AccountStatus status1 = new AccountStatus(id, false, false, false);
        AccountStatus status2 = new AccountStatus(id, false, false, false);
        AccountStatus status3 = new AccountStatus(UUID.randomUUID(), false, false, false);

        assertThat(status1).isEqualTo(status2);
        assertThat(status1).isNotEqualTo(status3);
        assertThat(status1.hashCode()).isEqualTo(status2.hashCode());
    }

    @Test
    void shouldHaveToStringForAccountStatus() {
        UUID id = UUID.randomUUID();
        AccountStatus status = new AccountStatus(id, true, false, false);

        String toString = status.toString();

        assertThat(toString).contains(id.toString());
        assertThat(toString).contains("isDeleted=true");
        assertThat(toString).contains("isBlocked=false");
        assertThat(toString).contains("isNotFound=false");
    }

    // === TO STRING TESTS ===

    @Test
    void shouldTestAccountDtoToString() {
        AccountDto dto = new AccountDto();
        dto.setEmail("test@example.com");
        dto.setFirstName("John");

        String toString = dto.toString();

        assertThat(toString).contains("test@example.com");
        assertThat(toString).contains("John");
    }

    @Test
    void shouldTestAccountByFilterDtoToString() {
        AccountByFilterDto dto = new AccountByFilterDto();
        dto.setPageSize(10);

        String toString = dto.toString();

        assertThat(toString).contains("pageSize=10");
    }

    @Test
    void shouldTestAccountSearchDtoToString() {
        AccountSearchDto dto = new AccountSearchDto();
        dto.setFirstName("John");

        String toString = dto.toString();

        assertThat(toString).contains("firstName=John");
    }
    // === JWT VALIDATION RESPONSE TESTS ===

    @Test
    void shouldCreateJwtValidationResponseWithDefaultConstructor() {
        JwtValidationResponse response = new JwtValidationResponse();
        response.setValid(true);
        response.setUserId("user-123");

        assertThat(response.isValid()).isTrue();
        assertThat(response.getUserId()).isEqualTo("user-123");
    }

    @Test
    void shouldCreateJwtValidationResponseWithParameterizedConstructor() {
        JwtValidationResponse response = new JwtValidationResponse(false, "user-456");

        assertThat(response.isValid()).isFalse();
        assertThat(response.getUserId()).isEqualTo("user-456");
    }

    @Test
    void shouldHandleNullValuesInJwtValidationResponse() {
        JwtValidationResponse response = new JwtValidationResponse();

        assertThat(response.isValid()).isFalse(); // boolean default
        assertThat(response.getUserId()).isNull();
    }

    // === VALIDATE REQUEST TESTS ===

    @Test
    void shouldCreateAndAccessValidateRequest() {
        ValidateRequest request = new ValidateRequest();
        request.setToken("jwt-token-123");

        assertThat(request.getToken()).isEqualTo("jwt-token-123");
    }

    @Test
    void shouldHandleNullTokenInValidateRequest() {
        ValidateRequest request = new ValidateRequest();

        assertThat(request.getToken()).isNull();
    }
}