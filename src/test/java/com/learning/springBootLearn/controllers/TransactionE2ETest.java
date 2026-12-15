package com.learning.springBootLearn.controllers;

import com.learning.springBootLearn.dto.LoginUserDto;
import com.learning.springBootLearn.dto.RegisterUserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TransactionE2ETest {

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTransaction_withValidData_returns200AndTransaction() throws Exception {
        String token = registerAndGetToken("transaction-create@example.com");
        int categoryId = createCustomCategory(token, "Food");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(125.50, "2026-12-15", "Groceries", categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.amount").value(125.50))
                .andExpect(jsonPath("$.date").value("2026-12-15"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.description").value("Groceries"))
                .andExpect(jsonPath("$.category").value("Food"));
    }

    @Test
    void createTransaction_withNegativeAmount_returns400() throws Exception {
        String token = registerAndGetToken("transaction-negative@example.com");
        int categoryId = createCustomCategory(token, "Food");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(-10, "2026-12-15", "Groceries", categoryId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_withMissingFields_returns400() throws Exception {
        String token = registerAndGetToken("transaction-missing@example.com");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_withUnknownCategory_returns404() throws Exception {
        String token = registerAndGetToken("transaction-category-missing@example.com");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(10, "2026-12-15", "Groceries", 99999)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTransaction_withAnotherUsersCategory_returns404() throws Exception {
        String ownerToken = registerAndGetToken("transaction-category-owner@example.com");
        String otherToken = registerAndGetToken("transaction-category-other@example.com");
        int otherCategoryId = createCustomCategory(ownerToken, "Owner category");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(10, "2026-12-15", "Groceries", otherCategoryId)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTransaction_withoutToken_returns403() throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(10, "2026-12-15", "Groceries", 1)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTransaction_withOwnId_returns200AndTransaction() throws Exception {
        String token = registerAndGetToken("transaction-get@example.com");
        int categoryId = createCustomCategory(token, "Salary");
        int id = createTransaction(token, 2000, "2026-12-01", "Monthly salary", categoryId);

        mockMvc.perform(get("/transactions/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(2000))
                .andExpect(jsonPath("$.description").value("Monthly salary"));
    }

    @Test
    void getTransaction_withUnknownOrAnotherUsersId_returns404() throws Exception {
        String token = registerAndGetToken("transaction-owner@example.com");
        String otherToken = registerAndGetToken("transaction-other@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 50, "2026-12-10", "Lunch", categoryId);

        mockMvc.perform(get("/transactions/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/transactions/" + id)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTransaction_withoutToken_returns403() throws Exception {
        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTransactions_returnsOnlyOwnPageWithRequestedPageSize() throws Exception {
        String token = registerAndGetToken("transaction-list@example.com");
        String otherToken = registerAndGetToken("transaction-list-other@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int otherCategoryId = createCustomCategory(otherToken, "Transport");
        int oldestId = createTransaction(token, 10, "2026-12-01", "Oldest", categoryId);
        int newestId = createTransaction(token, 20, "2026-12-15", "Newest", categoryId);
        createTransaction(otherToken, 999, "2026-12-20", "Other user", otherCategoryId);

        mockMvc.perform(get("/transactions")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "date,desc")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].id").value(newestId))
                .andExpect(jsonPath("$.content[1].id").value(oldestId))
                .andExpect(jsonPath("$.content[?(@.amount == 999)]").doesNotExist());
    }

    @Test
    void getTransactions_withoutToken_returns403() throws Exception {
        mockMvc.perform(get("/transactions"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateTransaction_withValidData_returns200AndUpdatesAllFields() throws Exception {
        String token = registerAndGetToken("transaction-update@example.com");
        int oldCategoryId = createCustomCategory(token, "Food");
        int newCategoryId = createCustomCategory(token, "Transport");
        int id = createTransaction(token, 30, "2026-12-01", "Old description", oldCategoryId);

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":75.25,\"date\":\"2026-12-18\",\"description\":\"New description\",\"categoryId\":" + newCategoryId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(75.25))
                .andExpect(jsonPath("$.date").value("2026-12-18"))
                .andExpect(jsonPath("$.description").value("New description"))
                .andExpect(jsonPath("$.category").value("Transport"));
    }

    @Test
    void updateTransaction_withPartialData_preservesUnchangedFields() throws Exception {
        String token = registerAndGetToken("transaction-partial@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Original", categoryId);

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Updated only\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(40))
                .andExpect(jsonPath("$.date").value("2026-12-02"))
                .andExpect(jsonPath("$.description").value("Updated only"))
                .andExpect(jsonPath("$.category").value("Food"));
    }

    @Test
    void updateTransaction_withNegativeOrMissingAmountHandlesContract() throws Exception {
        String token = registerAndGetToken("transaction-update-amount@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Original", categoryId);

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-5}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(40));
    }

    @Test
    void updateTransaction_withUnknownCategory_returns404() throws Exception {
        String token = registerAndGetToken("transaction-update-category-missing@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Original", categoryId);

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryId\":99999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTransaction_withUnknownOrAnotherUsersId_returns404() throws Exception {
        String token = registerAndGetToken("transaction-update-owner@example.com");
        String otherToken = registerAndGetToken("transaction-update-other@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Original", categoryId);

        mockMvc.perform(put("/transactions/99999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Missing\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Not allowed\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTransaction_withoutToken_returns403() throws Exception {
        mockMvc.perform(put("/transactions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Denied\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteTransaction_withOwnId_returns204AndRemovesIt() throws Exception {
        String token = registerAndGetToken("transaction-delete@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Delete me", categoryId);

        mockMvc.perform(delete("/transactions/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/transactions/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTransaction_withUnknownOrAnotherUsersId_returns404() throws Exception {
        String token = registerAndGetToken("transaction-delete-owner@example.com");
        String otherToken = registerAndGetToken("transaction-delete-other@example.com");
        int categoryId = createCustomCategory(token, "Food");
        int id = createTransaction(token, 40, "2026-12-02", "Original", categoryId);

        mockMvc.perform(delete("/transactions/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/transactions/" + id)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTransaction_withoutToken_returns403() throws Exception {
        mockMvc.perform(delete("/transactions/1"))
                .andExpect(status().isForbidden());
    }

    private String registerAndGetToken(String email) throws Exception {
        RegisterUserDto dto = new RegisterUserDto(email, PASSWORD, "Test User");
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        LoginUserDto loginDto = new LoginUserDto();
        loginDto.setEmail(email);
        loginDto.setPassword(PASSWORD);
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("token").asText();
    }

    private int createCustomCategory(String token, String name) throws Exception {
        String response = mockMvc.perform(post("/categories/custom")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"type\":\"EXPENSE\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asInt();
    }

    private int createTransaction(String token, double amount, String date, String description, int categoryId) throws Exception {
        String response = mockMvc.perform(post("/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionBody(amount, date, description, categoryId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("id").asInt();
    }

    private String transactionBody(double amount, String date, String description, int categoryId) {
        return "{\"amount\":" + amount
                + ",\"date\":\"" + date
                + "\",\"description\":\"" + description
                + "\",\"categoryId\":" + categoryId + "}";
    }
}
