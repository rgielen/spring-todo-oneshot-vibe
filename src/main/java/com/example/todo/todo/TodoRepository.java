package com.example.todo.todo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /**
     * Find all todos, ordered by creation date descending (newest first)
     */
    List<Todo> findAllByOrderByCreatedAtDesc();

    /**
     * Find only incomplete (open) todos, ordered by creation date descending
     */
    @Query("SELECT t FROM Todo t WHERE t.completed = false ORDER BY t.createdAt DESC")
    List<Todo> findAllOpenTodos();

    /**
     * Find completed todos only
     */
    List<Todo> findByCompletedTrueOrderByCreatedAtDesc();

    /**
     * Find incomplete todos only
     */
    List<Todo> findByCompletedFalseOrderByCreatedAtDesc();

}
