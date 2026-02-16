package com.example.todo.todo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo(
                1L,
                "Test Todo",
                "Test Details",
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    void shouldGetAllTodos() {
        // Given
        when(todoRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(testTodo));

        // When
        List<TodoResponse> result = todoService.getAllTodos(false);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTopic()).isEqualTo("Test Todo");
        verify(todoRepository).findAllByOrderByCreatedAtDesc();
        verify(todoRepository, never()).findAllOpenTodos();
    }

    @Test
    void shouldGetOnlyOpenTodos() {
        // Given
        when(todoRepository.findAllOpenTodos())
                .thenReturn(List.of(testTodo));

        // When
        List<TodoResponse> result = todoService.getAllTodos(true);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCompleted()).isFalse();
        verify(todoRepository).findAllOpenTodos();
        verify(todoRepository, never()).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void shouldGetTodoById() {
        // Given
        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(testTodo));

        // When
        TodoResponse result = todoService.getTodoById(1L);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTopic()).isEqualTo("Test Todo");
        verify(todoRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenTodoNotFound() {
        // Given
        when(todoRepository.findById(999L))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> todoService.getTodoById(999L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void shouldCreateTodo() {
        // Given
        TodoRequest request = new TodoRequest(
                "New Todo",
                "New Details",
                LocalDate.now().plusDays(2),
                LocalTime.of(15, 0),
                null
        );

        Todo savedTodo = new Todo(
                2L,
                request.getTopic(),
                request.getDetails(),
                request.getDueDate(),
                request.getDueTime(),
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoRepository.save(any(Todo.class)))
                .thenReturn(savedTodo);

        // When
        TodoResponse result = todoService.createTodo(request);

        // Then
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getTopic()).isEqualTo("New Todo");
        assertThat(result.getCompleted()).isFalse();
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void shouldCreateTodoWithCompletedFlag() {
        // Given
        TodoRequest request = new TodoRequest(
                "Completed Todo",
                null,
                null,
                null,
                true
        );

        Todo savedTodo = new Todo(
                3L,
                request.getTopic(),
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoRepository.save(any(Todo.class)))
                .thenReturn(savedTodo);

        // When
        TodoResponse result = todoService.createTodo(request);

        // Then
        assertThat(result.getCompleted()).isTrue();
    }

    @Test
    void shouldUpdateTodo() {
        // Given
        TodoRequest request = new TodoRequest(
                "Updated Topic",
                "Updated Details",
                LocalDate.now().plusDays(3),
                LocalTime.of(16, 0),
                true
        );

        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class)))
                .thenReturn(testTodo);

        // When
        TodoResponse result = todoService.updateTodo(1L, request);

        // Then
        assertThat(testTodo.getTopic()).isEqualTo("Updated Topic");
        assertThat(testTodo.getDetails()).isEqualTo("Updated Details");
        assertThat(testTodo.getCompleted()).isTrue();
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(testTodo);
    }

    @Test
    void shouldCompleteTodo() {
        // Given
        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class)))
                .thenReturn(testTodo);

        // When
        TodoResponse result = todoService.completeTodo(1L);

        // Then
        assertThat(testTodo.getCompleted()).isTrue();
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(testTodo);
    }

    @Test
    void shouldDeleteTodo() {
        // Given
        when(todoRepository.existsById(1L))
                .thenReturn(true);

        // When
        todoService.deleteTodo(1L);

        // Then
        verify(todoRepository).existsById(1L);
        verify(todoRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentTodo() {
        // Given
        when(todoRepository.existsById(999L))
                .thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> todoService.deleteTodo(999L))
                .isInstanceOf(TodoNotFoundException.class);
        verify(todoRepository, never()).deleteById(anyLong());
    }

}
