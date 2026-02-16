package com.example.todo.todo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TodoService {

    private static final Logger log = LoggerFactory.getLogger(TodoService.class);

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos(boolean showOnlyOpen) {
        log.debug("Fetching todos, showOnlyOpen={}", showOnlyOpen);

        List<Todo> todos = showOnlyOpen
                ? todoRepository.findAllOpenTodos()
                : todoRepository.findAllByOrderByCreatedAtDesc();

        return todos.stream()
                .map(TodoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {
        log.debug("Fetching todo with id={}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        return TodoResponse.from(todo);
    }

    @Transactional
    public TodoResponse createTodo(TodoRequest request) {
        log.debug("Creating new todo with topic={}", request.getTopic());

        Todo todo = new Todo();
        todo.setTopic(request.getTopic());
        todo.setDetails(request.getDetails());
        todo.setDueDate(request.getDueDate());
        todo.setDueTime(request.getDueTime());
        todo.setCompleted(request.getCompleted() != null ? request.getCompleted() : false);

        Todo saved = todoRepository.save(todo);
        log.info("Created todo with id={}", saved.getId());

        return TodoResponse.from(saved);
    }

    @Transactional
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        log.debug("Updating todo with id={}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        todo.setTopic(request.getTopic());
        todo.setDetails(request.getDetails());
        todo.setDueDate(request.getDueDate());
        todo.setDueTime(request.getDueTime());

        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }

        Todo updated = todoRepository.save(todo);
        log.info("Updated todo with id={}", updated.getId());

        return TodoResponse.from(updated);
    }

    @Transactional
    public TodoResponse completeTodo(Long id) {
        log.debug("Marking todo as completed, id={}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        todo.setCompleted(true);
        Todo updated = todoRepository.save(todo);

        log.info("Marked todo as completed, id={}", updated.getId());

        return TodoResponse.from(updated);
    }

    @Transactional
    public void deleteTodo(Long id) {
        log.debug("Deleting todo with id={}", id);

        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException(id);
        }

        todoRepository.deleteById(id);
        log.info("Deleted todo with id={}", id);
    }
}
