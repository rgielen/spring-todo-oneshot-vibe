package com.example.todo.todo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoRestController.class)
class TodoRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    @Test
    void shouldGetAllTodos() throws Exception {
        // Given
        TodoResponse todo = new TodoResponse(
                1L,
                "Test Todo",
                null,
                null,
                null,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.getAllTodos(false))
                .thenReturn(List.of(todo));

        // When & Then
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].topic").value("Test Todo"))
                .andExpect(jsonPath("$[0].completed").value(false));

        verify(todoService).getAllTodos(false);
    }

    @Test
    void shouldGetOnlyOpenTodos() throws Exception {
        // Given
        when(todoService.getAllTodos(true))
                .thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/todos?showOnlyOpen=true"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(todoService).getAllTodos(true);
    }

    @Test
    void shouldGetTodoById() throws Exception {
        // Given
        TodoResponse todo = new TodoResponse(
                1L,
                "Test Todo",
                "Test Details",
                null,
                null,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.getTodoById(1L))
                .thenReturn(todo);

        // When & Then
        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.topic").value("Test Todo"))
                .andExpect(jsonPath("$.details").value("Test Details"));

        verify(todoService).getTodoById(1L);
    }

    @Test
    void shouldReturn404WhenTodoNotFound() throws Exception {
        // Given
        when(todoService.getTodoById(999L))
                .thenThrow(new TodoNotFoundException(999L));

        // When & Then
        mockMvc.perform(get("/api/todos/999"))
                .andExpect(status().isNotFound());

        verify(todoService).getTodoById(999L);
    }

    @Test
    void shouldCreateTodo() throws Exception {
        // Given
        TodoRequest request = new TodoRequest(
                "New Todo",
                "New Details",
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                null
        );

        TodoResponse response = new TodoResponse(
                1L,
                request.getTopic(),
                request.getDetails(),
                request.getDueDate(),
                request.getDueTime(),
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.createTodo(any(TodoRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.topic").value("New Todo"));

        verify(todoService).createTodo(any(TodoRequest.class));
    }

    @Test
    void shouldReturn400WhenCreatingTodoWithInvalidData() throws Exception {
        // Given - Empty topic
        TodoRequest request = new TodoRequest(
                "",
                null,
                null,
                null,
                null
        );

        // When & Then
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(todoService, never()).createTodo(any());
    }

    @Test
    void shouldUpdateTodo() throws Exception {
        // Given
        TodoRequest request = new TodoRequest(
                "Updated Todo",
                "Updated Details",
                null,
                null,
                true
        );

        TodoResponse response = new TodoResponse(
                1L,
                request.getTopic(),
                request.getDetails(),
                null,
                null,
                request.getCompleted(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.updateTodo(eq(1L), any(TodoRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.topic").value("Updated Todo"))
                .andExpect(jsonPath("$.completed").value(true));

        verify(todoService).updateTodo(eq(1L), any(TodoRequest.class));
    }

    @Test
    void shouldCompleteTodo() throws Exception {
        // Given
        TodoResponse response = new TodoResponse(
                1L,
                "Test Todo",
                null,
                null,
                null,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.completeTodo(1L))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(patch("/api/todos/1/complete"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.completed").value(true));

        verify(todoService).completeTodo(1L);
    }

    @Test
    void shouldDeleteTodo() throws Exception {
        // Given
        doNothing().when(todoService).deleteTodo(1L);

        // When & Then
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        verify(todoService).deleteTodo(1L);
    }

}
