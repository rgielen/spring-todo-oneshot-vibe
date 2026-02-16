package com.example.todo.todo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoViewController.class)
class TodoViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoService todoService;

    @Test
    void shouldRenderIndexPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().contentType("text/html;charset=UTF-8"));
    }

    @Test
    void shouldRenderTodoList() throws Exception {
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

        when(todoService.getAllTodos(false))
                .thenReturn(List.of(todo));

        // When & Then
        mockMvc.perform(get("/todos/list"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-list :: todo-list"))
                .andExpect(model().attributeExists("todos"))
                .andExpect(content().string(containsString("Test Todo")));

        verify(todoService).getAllTodos(false);
    }

    @Test
    void shouldRenderEmptyTodoList() throws Exception {
        // Given
        when(todoService.getAllTodos(false))
                .thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/todos/list"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-list :: todo-list"))
                .andExpect(content().string(containsString("No todos found")));
    }

    @Test
    void shouldRenderOnlyOpenTodos() throws Exception {
        // Given
        when(todoService.getAllTodos(true))
                .thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/todos/list?showOnlyOpen=true"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-list :: todo-list"));

        verify(todoService).getAllTodos(true);
    }

    @Test
    void shouldRenderTodoForm() throws Exception {
        mockMvc.perform(get("/todos/form"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-form :: todo-form"));
    }

    @Test
    void shouldCreateTodoAndReturnUpdatedList() throws Exception {
        // Given
        TodoResponse created = new TodoResponse(
                1L,
                "New Todo",
                "New Details",
                null,
                null,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(todoService.createTodo(any(TodoRequest.class)))
                .thenReturn(created);
        when(todoService.getAllTodos(false))
                .thenReturn(List.of(created));

        // When & Then
        mockMvc.perform(post("/todos")
                        .param("topic", "New Todo")
                        .param("details", "New Details"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-list :: todo-list"))
                .andExpect(model().attributeExists("todos"))
                .andExpect(content().string(containsString("New Todo")));

        verify(todoService).createTodo(any(TodoRequest.class));
        verify(todoService).getAllTodos(false);
    }

    @Test
    void shouldCreateTodoWithDueDateAndTime() throws Exception {
        // Given
        TodoResponse response = new TodoResponse();
        response.setId(1L);
        response.setTopic("Todo");
        response.setCompleted(false);

        when(todoService.createTodo(any(TodoRequest.class)))
                .thenReturn(response);
        when(todoService.getAllTodos(false))
                .thenReturn(List.of());

        // When & Then
        mockMvc.perform(post("/todos")
                        .param("topic", "Todo with Due Date")
                        .param("dueDate", "2026-12-31")
                        .param("dueTime", "14:30"))
                .andExpect(status().isOk());

        verify(todoService).createTodo(any(TodoRequest.class));
    }

    @Test
    void shouldCompleteTodoAndReturnUpdatedItem() throws Exception {
        // Given
        TodoResponse completed = new TodoResponse(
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
                .thenReturn(completed);

        // When & Then
        mockMvc.perform(post("/todos/1/complete"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-item :: todo-item(todo=${todo})"))
                .andExpect(model().attributeExists("todo"))
                .andExpect(content().string(containsString("Completed")));

        verify(todoService).completeTodo(1L);
    }

    @Test
    void shouldDeleteTodo() throws Exception {
        // Given
        doNothing().when(todoService).deleteTodo(1L);

        // When & Then
        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/todo-item :: empty"));

        verify(todoService).deleteTodo(1L);
    }

}
