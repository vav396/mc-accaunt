package ru.skillbox.socialnetwork.account.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.skillbox.socialnetwork.account.dto.*;
import ru.skillbox.socialnetwork.account.service.AccountService;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private ObjectMapper objectMapper;
    private UUID testUserId;
    private AccountDto testAccountDto;
    private AccountByFilterDto testFilterDto;

    @BeforeEach
    void setUp() {

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();

        testUserId = UUID.randomUUID();

        testAccountDto = new AccountDto();
        testAccountDto.setId(testUserId);
        testAccountDto.setEmail("test@example.com");
        testAccountDto.setFirstName("John");
        testAccountDto.setLastName("Doe");
        testAccountDto.setRegDate(LocalDateTime.now());

        testFilterDto = new AccountByFilterDto();
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("John");
        testFilterDto.setAccountSearchDto(searchDto);
        testFilterDto.setPageSize(10);
        testFilterDto.setPageNumber(0);

        // Очищаем SecurityContext перед каждым тестом
        SecurityContextHolder.clearContext();
    }

    // === ТЕСТЫ БЕЗ АУТЕНТИФИКАЦИИ  ===

    @Test
    void shouldGetAccountById() throws Exception {
        when(accountService.getAccountById(testUserId)).thenReturn(testAccountDto);

        mockMvc.perform(get("/api/v1/account/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void shouldGetAllAccounts() throws Exception {
        Page<AccountDto> page = new PageImpl<>(Collections.singletonList(testAccountDto));
        when(accountService.getAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/v1/account")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("test@example.com"));
    }

    @Test
    void shouldCreateAccount() throws Exception {
        AccountDto simpleDto = new AccountDto();
        simpleDto.setEmail("test@example.com");
        simpleDto.setFirstName("John");
        simpleDto.setLastName("Doe");

        when(accountService.createAccount(any(AccountDto.class))).thenReturn(testAccountDto);

        mockMvc.perform(post("/api/v1/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(simpleDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()));
    }

    @Test
    void shouldBlockAccount() throws Exception {
        Mockito.doNothing().when(accountService).blockAccount(testUserId);

        mockMvc.perform(put("/api/v1/account/block/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(content().string("Account blocked successfully"));
    }

    @Test
    void shouldUnblockAccount() throws Exception {
        Mockito.doNothing().when(accountService).unblockAccount(testUserId);

        mockMvc.perform(delete("/api/v1/account/block/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(content().string("Account unblocked successfully"));
    }

    @Test
    void shouldSearchAccountsByFilter() throws Exception {
        Page<AccountDto> page = new PageImpl<>(Collections.singletonList(testAccountDto));
        when(accountService.searchByFilter(any(AccountByFilterDto.class))).thenReturn(page);

        mockMvc.perform(post("/api/v1/account/searchByFilter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testFilterDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("John"));
    }

    @Test
    void shouldFindAccountsByIds() throws Exception {
        List<UUID> ids = Arrays.asList(testUserId, UUID.randomUUID());
        when(accountService.find(ids)).thenReturn(Collections.singletonList(testAccountDto));

        mockMvc.perform(post("/api/v1/account/find")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(testUserId.toString()));
    }

    @Test
    void shouldGetAccountStatus() throws Exception {
        AccountStatus status = new AccountStatus(testUserId, false, false, false);
        when(accountService.getAccountStatus(testUserId)).thenReturn(status);

        mockMvc.perform(get("/api/v1/account/status/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()))
                .andExpect(jsonPath("$.isDeleted").value(false))
                .andExpect(jsonPath("$.isBlocked").value(false))
                .andExpect(jsonPath("$.isNotFound").value(false));
    }

    // === ТЕСТЫ С АУТЕНТИФИКАЦИЕЙ (/me endpoints) ===

    private void setupAuthentication() {

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(testUserId.toString(), null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void shouldGetCurrentAccount() throws Exception {
        setupAuthentication();
        when(accountService.getAccountById(testUserId)).thenReturn(testAccountDto);

        mockMvc.perform(get("/api/v1/account/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void shouldUpdateCurrentAccount() throws Exception {
        setupAuthentication();
        when(accountService.updateCurrentAccount(eq(testUserId), any(AccountDto.class)))
                .thenReturn(testAccountDto);

        AccountDto updateDto = new AccountDto();
        updateDto.setFirstName("UpdatedName");
        updateDto.setLastName("UpdatedLastName");

        mockMvc.perform(put("/api/v1/account/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testUserId.toString()));
    }

    @Test
    void shouldDeleteCurrentAccount() throws Exception {
        setupAuthentication();
        Mockito.doNothing().when(accountService).deleteAccount(testUserId);

        mockMvc.perform(delete("/api/v1/account/me"))
                .andExpect(status().isOk())
                .andExpect(content().string("Account deleted successfully"));
    }

    // === ТЕСТЫ НА ОШИБКИ ===

    @Test
    void shouldHandleEmptySearchResults() throws Exception {
        Page<AccountDto> emptyPage = new PageImpl<>(Collections.emptyList());
        when(accountService.searchByFilter(any(AccountByFilterDto.class))).thenReturn(emptyPage);

        mockMvc.perform(post("/api/v1/account/searchByFilter")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testFilterDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void shouldHandleEmptyIdsList() throws Exception {
        List<UUID> emptyIds = Collections.emptyList();
        when(accountService.find(emptyIds)).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/api/v1/account/find")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyIds)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldSearchAccountsWithQueryParams() throws Exception {
        Page<AccountDto> page = new PageImpl<>(Collections.singletonList(testAccountDto));
        when(accountService.searchWithPagination(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/account/search")
                        .param("firstName", "John")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
