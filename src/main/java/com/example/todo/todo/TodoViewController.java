package com.example.todo.todo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
public class TodoViewController {

    private static final Logger log = LoggerFactory.getLogger(TodoViewController.class);

    private final TodoService todoService;

    public TodoViewController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/")
    public String index() {
        log.debug("Serving index page");
        return "index";
    }

    @GetMapping("/todos/list")
    public String getTodoList(
            @RequestParam(defaultValue = "false") boolean showOnlyOpen,
            Model model
    ) {
        log.debug("Fetching todo list, showOnlyOpen={}", showOnlyOpen);

        List<TodoResponse> todos = todoService.getAllTodos(showOnlyOpen);
        model.addAttribute("todos", todos);

        return "fragments/todo-list :: todo-list";
    }

    @GetMapping("/todos/form")
    public String getTodoForm() {
        log.debug("Serving todo form");
        return "fragments/todo-form :: todo-form";
    }

    @PostMapping("/todos")
    public String createTodo(
            @RequestParam String topic,
            @RequestParam(required = false) String details,
            @RequestParam(required = false) LocalDate dueDate,
            @RequestParam(required = false) LocalTime dueTime,
            Model model
    ) {
        log.debug("Creating todo from form, topic={}", topic);

        TodoRequest request = new TodoRequest(topic, details, dueDate, dueTime, null);
        todoService.createTodo(request);

        // Return updated list (all todos after creation)
        List<TodoResponse> todos = todoService.getAllTodos(false);
        model.addAttribute("todos", todos);

        return "fragments/todo-list :: todo-list";
    }

    @PostMapping("/todos/{id}/complete")
    public String completeTodo(@PathVariable Long id, Model model) {
        log.debug("Marking todo as completed, id={}", id);

        TodoResponse completed = todoService.completeTodo(id);
        model.addAttribute("todo", completed);

        return "fragments/todo-item :: todo-item(todo=${todo})";
    }

    @DeleteMapping("/todos/{id}")
    public String deleteTodo(@PathVariable Long id) {
        log.debug("Deleting todo, id={}", id);

        todoService.deleteTodo(id);

        // Return empty response - HTMx will swap out the element
        return "fragments/todo-item :: empty";
    }
}
