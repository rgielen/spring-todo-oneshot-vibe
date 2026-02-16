package com.example.todo.todo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TodoRepositoryTest {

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
    private TodoRepository todoRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void shouldSaveAndRetrieveTodo() {
        // Given
        Todo todo = new Todo();
        todo.setTopic("Test Todo");
        todo.setDetails("Test Details");
        todo.setDueDate(LocalDate.now().plusDays(1));
        todo.setDueTime(LocalTime.of(14, 0));
        todo.setCompleted(false);

        // When
        Todo saved = todoRepository.save(todo);
        entityManager.flush();
        entityManager.clear();

        // Then
        Todo retrieved = todoRepository.findById(saved.getId()).orElseThrow();
        assertThat(retrieved.getTopic()).isEqualTo("Test Todo");
        assertThat(retrieved.getDetails()).isEqualTo("Test Details");
        assertThat(retrieved.getDueDate()).isEqualTo(LocalDate.now().plusDays(1));
        assertThat(retrieved.getDueTime()).isEqualTo(LocalTime.of(14, 0));
        assertThat(retrieved.getCompleted()).isFalse();
        assertThat(retrieved.getCreatedAt()).isNotNull();
        assertThat(retrieved.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldSetCreatedAtAndUpdatedAtAutomatically() {
        // Given
        Todo todo = new Todo();
        todo.setTopic("Test Todo");
        todo.setCompleted(false);

        // When
        Todo saved = todoRepository.save(todo);
        entityManager.flush();

        // Then
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldFindAllOrderedByCreatedAtDesc() {
        // Given
        Todo todo1 = new Todo();
        todo1.setTopic("First");
        todo1.setCompleted(false);
        todo1 = todoRepository.save(todo1);
        entityManager.flush();

        Todo todo2 = new Todo();
        todo2.setTopic("Second");
        todo2.setCompleted(false);
        todo2 = todoRepository.save(todo2);
        entityManager.flush();

        Todo todo3 = new Todo();
        todo3.setTopic("Third");
        todo3.setCompleted(true);
        todo3 = todoRepository.save(todo3);
        entityManager.flush();

        // When
        List<Todo> todos = todoRepository.findAllByOrderByCreatedAtDesc();

        // Then
        assertThat(todos).hasSize(3);
        assertThat(todos.get(0).getTopic()).isEqualTo("Third");
        assertThat(todos.get(1).getTopic()).isEqualTo("Second");
        assertThat(todos.get(2).getTopic()).isEqualTo("First");
    }

    @Test
    void shouldFindOnlyOpenTodos() {
        // Given
        Todo open1 = new Todo();
        open1.setTopic("Open 1");
        open1.setCompleted(false);
        todoRepository.save(open1);

        Todo completed = new Todo();
        completed.setTopic("Completed");
        completed.setCompleted(true);
        todoRepository.save(completed);

        Todo open2 = new Todo();
        open2.setTopic("Open 2");
        open2.setCompleted(false);
        todoRepository.save(open2);

        entityManager.flush();

        // When
        List<Todo> openTodos = todoRepository.findAllOpenTodos();

        // Then
        assertThat(openTodos).hasSize(2);
        assertThat(openTodos).extracting(Todo::getTopic)
                .containsExactlyInAnyOrder("Open 1", "Open 2");
    }

    @Test
    void shouldFindCompletedTodosOnly() {
        // Given
        Todo open = new Todo();
        open.setTopic("Open");
        open.setCompleted(false);
        todoRepository.save(open);

        Todo completed1 = new Todo();
        completed1.setTopic("Completed 1");
        completed1.setCompleted(true);
        todoRepository.save(completed1);

        Todo completed2 = new Todo();
        completed2.setTopic("Completed 2");
        completed2.setCompleted(true);
        todoRepository.save(completed2);

        entityManager.flush();

        // When
        List<Todo> completedTodos = todoRepository.findByCompletedTrueOrderByCreatedAtDesc();

        // Then
        assertThat(completedTodos).hasSize(2);
        assertThat(completedTodos).extracting(Todo::getTopic)
                .containsExactlyInAnyOrder("Completed 1", "Completed 2");
    }

    @Test
    void shouldFindIncompleteTodosOnly() {
        // Given
        Todo open1 = new Todo();
        open1.setTopic("Open 1");
        open1.setCompleted(false);
        todoRepository.save(open1);

        Todo completed = new Todo();
        completed.setTopic("Completed");
        completed.setCompleted(true);
        todoRepository.save(completed);

        Todo open2 = new Todo();
        open2.setTopic("Open 2");
        open2.setCompleted(false);
        todoRepository.save(open2);

        entityManager.flush();

        // When
        List<Todo> incompleteTodos = todoRepository.findByCompletedFalseOrderByCreatedAtDesc();

        // Then
        assertThat(incompleteTodos).hasSize(2);
        assertThat(incompleteTodos).extracting(Todo::getTopic)
                .containsExactlyInAnyOrder("Open 1", "Open 2");
    }

}
