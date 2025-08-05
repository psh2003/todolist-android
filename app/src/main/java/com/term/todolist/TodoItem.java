package com.term.todolist;

import java.util.Objects;

public class TodoItem {
    private long id;
    private String title;
    private String description;
    private String priority; // HIGH, MEDIUM, LOW
    private String category;
    private long dueDate;
    private boolean completed;
    private long createdAt;

    public TodoItem(long id, String title, String description, String priority,
                    String category, long dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.completed = completed;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TodoItem todoItem = (TodoItem) o;
        return id == todoItem.id &&
                dueDate == todoItem.dueDate &&
                completed == todoItem.completed &&
                createdAt == todoItem.createdAt &&
                Objects.equals(title, todoItem.title) &&
                Objects.equals(description, todoItem.description) &&
                Objects.equals(priority, todoItem.priority) &&
                Objects.equals(category, todoItem.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, priority, category, dueDate, completed, createdAt);
    }
}
