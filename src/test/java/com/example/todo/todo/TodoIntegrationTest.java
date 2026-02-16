package com.example.todo.todo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Transactional
class TodoIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void shouldCompleteFullTodoLifecycle() throws Exception {
        // 1. Create a new todo
        TodoRequest createRequest = new TodoRequest(
                "Integration Test Todo",
                "Testing full lifecycle",
                LocalDate.now().plusDays(7),
                LocalTime.of(15, 30),
                null
        );

        String createResponse = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.topic").value("Integration Test Todo"))
                .andExpect(jsonPath("$.completed").value(false))
                .andReturn().getResponse().getContentAsString();

        Long todoId = objectMapper.readTree(createResponse).get("id").asLong();

        // 2. Get the created todo
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("Integration Test Todo"))
                .andExpect(jsonPath("$.details").value("Testing full lifecycle"));

        // 3. Update the todo
        TodoRequest updateRequest = new TodoRequest(
                "Updated Integration Test",
                "Updated details",
                LocalDate.now().plusDays(10),
                LocalTime.of(16, 0),
                false
        );

        mockMvc.perform(put("/api/todos/" + todoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("Updated Integration Test"))
                .andExpect(jsonPath("$.details").value("Updated details"));

        // 4. Mark as completed
        mockMvc.perform(patch("/api/todos/" + todoId + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        // 5. Verify it appears in "all" but not in "open only"
        mockMvc.perform(get("/api/todos?showOnlyOpen=false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/todos?showOnlyOpen=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 6. Delete the todo
        mockMvc.perform(delete("/api/todos/" + todoId))
                .andExpect(status().isNoContent());

        // 7. Verify it's gone
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFilterOpenTodosCorrectly() throws Exception {
        // Create open todo
        TodoRequest openRequest = new TodoRequest(
                "Open Todo",
                null,
                null,
                null,
                null
        );

        String openResponse = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(openRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long openTodoId = objectMapper.readTree(openResponse).get("id").asLong();

        // Create completed todo
        TodoRequest completedRequest = new TodoRequest(
                "Completed Todo",
                null,
                null,
                null,
                true
        );

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(completedRequest)))
                .andExpect(status().isCreated());

        // Get all todos
        mockMvc.perform(get("/api/todos?showOnlyOpen=false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Get only open todos
        mockMvc.perform(get("/api/todos?showOnlyOpen=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].topic").value("Open Todo"));
    }

    @Test
    void shouldValidateRequiredFields() throws Exception {
        // Missing topic
        TodoRequest invalidRequest = new TodoRequest(
                null,
                "Has details but no topic",
                null,
                null,
                null
        );

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleNonExistentTodo() throws Exception {
        mockMvc.perform(get("/api/todos/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/todos/99999"))
                .andExpect(status().isNotFound());

        TodoRequest updateRequest = new TodoRequest(
                "Update",
                null,
                null,
                null,
                null
        );

        mockMvc.perform(put("/api/todos/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSortTodosByCreatedAtDescending() throws Exception {
        // Create multiple todos
        for (int i = 1; i <= 3; i++) {
            TodoRequest request = new TodoRequest(
                    "Todo " + i,
                    null,
                    null,
                    null,
                    null
            );

            mockMvc.perform(post("/api/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            Thread.sleep(100); // Ensure different timestamps
        }

        // Get all todos
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].topic").value("Todo 3")) // Newest first
                .andExpect(jsonPath("$[1].topic").value("Todo 2"))
                .andExpect(jsonPath("$[2].topic").value("Todo 1"));
    }

}
