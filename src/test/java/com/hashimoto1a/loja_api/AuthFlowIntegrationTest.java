package com.hashimoto1a.loja_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class AuthFlowIntegrationTest {

    private static final String PASSWORD = "senha12345";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private String newEmail() {
        return "user-" + UUID.randomUUID() + "@gmail.com";
    }

    private String json(String email, String password) {
        return """
                {"name":"Maria da Silva","email":"%s","password":"%s"}
                """.formatted(email, password);
    }

    private void register(String email) throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(json(email, PASSWORD)))
                .andExpect(status().isCreated());
    }

    private String loginAndGetToken(String email) throws Exception {
        String body = mockMvc.perform(post("/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(json(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    @Test
    void registerValidUserWithoutReturningPassword() throws Exception {
        String email = newEmail();
        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(json(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void rejectDuplicateEmail() throws Exception {
        String email = newEmail();
        register(email);
        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(json(email, PASSWORD)))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectLoginWithIncorrectPassword() throws Exception {
        String email = newEmail();
        register(email);
        mockMvc.perform(post("/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(json(email, "incorrectPassword")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void profileRequestsValidToken() throws Exception {
        String email = newEmail();
        register(email);
        String token = loginAndGetToken(email);

        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

    }
}