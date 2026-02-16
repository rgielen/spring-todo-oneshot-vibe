package com.example.todo.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public class TodoRequest {

    @NotBlank(message = "Topic is required")
    @Size(max = 255, message = "Topic must not exceed 255 characters")
    private String topic;

    @Size(max = 5000, message = "Details must not exceed 5000 characters")
    private String details;

    private LocalDate dueDate;

    private LocalTime dueTime;

    private Boolean completed;

    public TodoRequest() {
    }

    public TodoRequest(String topic, String details, LocalDate dueDate, LocalTime dueTime, Boolean completed) {
        this.topic = topic;
        this.details = details;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.completed = completed;
    }

    // Getters and Setters
    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalTime dueTime) {
        this.dueTime = dueTime;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
}
