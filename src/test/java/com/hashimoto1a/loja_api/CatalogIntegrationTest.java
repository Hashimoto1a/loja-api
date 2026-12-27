package com.hashimoto1a.loja_api;

import com.jayway.jsonpath.JsonPath;
import org.apache.tomcat.util.http.parser.Authorization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class CatalogIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    private String login(String email, String password) throws Exception{
        String body = mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"%s"}
                        """.formatted(email, password)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    private String adminToken() throws Exception{
        return login("admin@gmail.com", "admin12345");
    }

    private String customerToken() throws Exception{
        String email = "customer-" + UUID.randomUUID() + "@gmail.com";
        mockMvc.perform(post("/auth/register")
                .contentType(APPLICATION_JSON)
                .content("""
                        {"name":"customer","email":"%s","password":"password1234"}
                        """.formatted(email)))
            .andExpect(status().isCreated());
        return login(email, "password1234");
    }

    private long createCategory(String token) throws Exception{
        String body = mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content("""
                        {"name":"Category %s"}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    private String productJson(Long categoryId, String price){
        return """
                {"categoryId":%d,"name":"T-shirt","description":"cotton","price":%s,"stockQuantity":10}
                """.formatted(categoryId, price);
    }

    private long createProduct(String token, Long categoryId) throws Exception{
        String body = mockMvc.perform(post("/products")
                .header("Authorization", "Bearer " + token)
                .contentType(APPLICATION_JSON)
                .content(productJson(categoryId, "49.90")))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    @Test
    void anyoneCanListProducts() throws Exception{
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());
    }

    @Test
    void guestCannotCreateCategory() throws Exception{
        mockMvc.perform(post("/categories")
                .contentType(APPLICATION_JSON)
                .content("{\"name\":\"Clothing\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotCreateCategory() throws Exception{
        mockMvc.perform(post("/categories")
                .header("Authorization", "Bearer " + customerToken())
                .contentType(APPLICATION_JSON)
                .content("{\"name\":\"Clothing\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateProductButCannotSetNegativePrice() throws Exception{
        String token = adminToken();
        long categoryId = createCategory(token);

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(productJson(categoryId, "49.90")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(post("/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(productJson(categoryId, "-1")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void softDeleteHidesTheProduct() throws Exception{
        String token = adminToken();
        long productId = createProduct(token, createCategory(token));

        mockMvc.perform(delete("/products/" + productId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/" + productId))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotDeleteCategoryThatContainsProducts() throws Exception{
        String token = adminToken();
        long categoryId = createCategory(token);
        createProduct(token, categoryId);

        mockMvc.perform(delete("/categories/" + categoryId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isConflict());
    }
}
