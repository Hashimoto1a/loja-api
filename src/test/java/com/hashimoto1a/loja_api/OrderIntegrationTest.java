package com.hashimoto1a.loja_api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class OrderIntegrationTest {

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

    private long createProduct(String adminToken, int stock) throws Exception{
        String categoryBody = mockMvc.perform(post("/categories")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(APPLICATION_JSON)
                    .content("""
                            {"name":"Category %s"}
                            """.formatted(UUID.randomUUID())))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        Number categoryId = JsonPath.read(categoryBody, "$.id");

        String productBody = mockMvc.perform(post("/products")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(APPLICATION_JSON)
                    .content("""
                            {"categoryId":%d,"name":"Product","description":"Test","price":10.00,"stockQuantity":%d}   
                            """.formatted(categoryId.longValue(), stock)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        Number productId = JsonPath.read(productBody, "$.id");
        return productId.longValue();
    }

    private String orderJson(long productId, int quantity){
        return """
                {"items":[{"productId":%d,"quantity":%d}]}
                """.formatted(productId, quantity);
    }

    private int stockOf(long productId) throws Exception{
        String body = mockMvc.perform(get("/products/" + productId))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString();
        Number stock = JsonPath.read(body, "$.stockQuantity");
        return stock.intValue();
    }

    private String createOrder(String token, long productId, int quantity) throws Exception {
        String body = mockMvc.perform(post("/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(orderJson(productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private int orderStatusCode(String token, long productId) throws Exception{
        return mockMvc.perform(post("/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(orderJson(productId, 1)))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void createsOrderCalculatesTotalAndReducesStock() throws Exception{
        long productId = createProduct(adminToken(), 5);

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + customerToken())
                .contentType(APPLICATION_JSON)
                .content(orderJson(productId, 2)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.totalAmount").value(20));
        assertThat(stockOf(productId)).isEqualTo(3);
    }

    @Test
    void orderRequestsAuthentication() throws Exception{
        mockMvc.perform(post("/orders")
                .contentType(APPLICATION_JSON)
                .content(orderJson(1, 1)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsQuantityAboveStockWithoutChangingStock() throws Exception{
        long productId = createProduct(adminToken(), 5);

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + customerToken())
                .contentType(APPLICATION_JSON)
                .content(orderJson(productId, 10)))
            .andExpect(status().isConflict());

        assertThat(stockOf(productId)).isEqualTo(5);
    }

    @Test
    void rollsBackOthersStockChangesWhenOneItemFails() throws Exception{
        long productId = createProduct(adminToken(), 5);
        String body = """
            {"items":[{"productId":%d,"quantity":1},{"productId":999999,"quantity":1}]}
            """.formatted(productId);

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + customerToken())
                .contentType(APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
        assertThat(stockOf(productId)).isEqualTo(5);
    }

    @Test
    void userCannotAccessAnotherUserOrder() throws Exception{
        long productId = createProduct(adminToken(), 5);
        String orderId = createOrder(customerToken(),productId, 1);

        mockMvc.perform(get("/orders/" + orderId)
                .header("Authorization", "Bearer " + customerToken()))
            .andExpect(status().isNotFound());

    }

    @Test
    void cancellationRestoresStockAndCanOnlyHappenOnce() throws Exception{
        long productId = createProduct(adminToken(), 5);
        String token = customerToken();
        String orderId = createOrder(token, productId, 2);
        assertThat(stockOf(productId)).isEqualTo(3);

        mockMvc.perform(post("/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertThat(stockOf(productId)).isEqualTo(5);

        mockMvc.perform(post("/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isConflict());
        assertThat(stockOf(productId)).isEqualTo(5);
    }

    @Test
    void concurrentOrdersForLastItemDoNotOversellStock() throws Exception{
        long productId = createProduct(adminToken(), 1);
        String tokenA = customerToken();
        String tokenB = customerToken();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<Integer> buyerA = () -> {
            start.await();
            return orderStatusCode(tokenA, productId);
        };
        Callable<Integer> buyerB = () -> {
            start.await();
            return orderStatusCode(tokenB, productId);
        };

        Future<Integer> resultA = pool.submit(buyerA);
        Future<Integer> resultB = pool.submit(buyerB);
        start.countDown();

        List<Integer> statuses = List.of(resultA.get(15, TimeUnit.SECONDS),
                resultB.get(15, TimeUnit.SECONDS));
        pool.shutdown();

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(stockOf(productId)).isZero();


    }




}
