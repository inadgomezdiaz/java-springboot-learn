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
class CategoryE2ETest{

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGlobalCategory_withValidData_returns201AndCategory() throws Exception {
        String token = registerAndGetToken("global@example.com");

        mockMvc.perform(post("/categories/global")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryBody("Salary", "INCOME")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Salary"))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    void createCustomCategory_withoutToken_returns403() throws Exception {
        mockMvc.perform(post("/categories/custom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryBody("Groceries", "EXPENSE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getCategories_returnsGlobalAndOwnCategoriesOnly() throws Exception {
        String ownerToken = registerAndGetToken("category-owner@example.com");
        String otherToken = registerAndGetToken("category-other@example.com");
        int globalId = createGlobalCategory(ownerToken, "Salary");
        int ownId = createCustomCategory(ownerToken, "Groceries");
        int otherId = createCustomCategory(otherToken, "Transport");

        mockMvc.perform(get("/categories")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + globalId + ")]").exists())
                .andExpect(jsonPath("$[?(@.id == " + ownId + ")]").exists())
                .andExpect(jsonPath("$[?(@.id == " + otherId + ")]").doesNotExist());
    }

    @Test
    void updateCategory_withPartialData_preservesUnchangedFields() throws Exception {
        String token = registerAndGetToken("category-update@example.com");
        int categoryId = createCustomCategory(token, "Groceries");

        mockMvc.perform(put("/categories/" + categoryId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Food\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId))
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }

    @Test
    void updateCategory_withUnknownId_returns404() throws Exception {
        String token = registerAndGetToken("category-missing@example.com");

        mockMvc.perform(put("/categories/99999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Food\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCategory_withExistingId_returns204AndRemovesCategory() throws Exception {
        String token = registerAndGetToken("category-delete@example.com");
        int categoryId = createCustomCategory(token, "Groceries");

        mockMvc.perform(delete("/categories/" + categoryId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + categoryId + ")]").doesNotExist());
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

    private int createGlobalCategory(String token, String name) throws Exception {
        return createCategory(token, "/categories/global", name);
    }

    private int createCustomCategory(String token, String name) throws Exception {
        return createCategory(token, "/categories/custom", name);
    }

    private int createCategory(String token, String path, String name) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryBody(name, "EXPENSE")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("id").asInt();
    }

    private String categoryBody(String name, String type) {
        return "{\"name\": \"" + name + "\", \"type\": \"" + type + "\"}";
    }
}
