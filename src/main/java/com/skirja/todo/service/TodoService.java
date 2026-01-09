package com.skirja.todo.service;

import com.skirja.todo.dto.TodoRequest;
import com.skirja.todo.dto.TodoResponse;
import com.skirja.todo.entity.Category;
import com.skirja.todo.entity.Priority;
import com.skirja.todo.entity.User;

import java.util.List;

/**
 * Service interface for Todo operations.
 * Handles CRUD operations for todos with filtering and sorting.
 */
public interface TodoService {

    /**
     * Create a new todo.
     *
     * @param todoRequest the todo request data
     * @param user the authenticated user
     * @return the created todo response
     */
    TodoResponse createTodo(TodoRequest todoRequest, User user);

    /**
     * Get todos with optional filters and sorting.
     *
     * @param user the authenticated user
     * @param category optional category filter
     * @param priority optional priority filter
     * @param completed optional completed status filter
     * @param sortBy optional sort field (createdAt, priority, dueDate)
     * @return list of todo responses
     */
    List<TodoResponse> getTodos(User user, Category category, Priority priority, 
                               Boolean completed, String sortBy);

    /**
     * Get a todo by ID.
     *
     * @param id the todo ID
     * @param user the authenticated user
     * @return the todo response
     */
    TodoResponse getTodoById(Long id, User user);

    /**
     * Update a todo.
     *
     * @param id the todo ID
     * @param todoRequest the todo request data
     * @param user the authenticated user
     * @return the updated todo response
     */
    TodoResponse updateTodo(Long id, TodoRequest todoRequest, User user);

    /**
     * Delete a todo.
     *
     * @param id the todo ID
     * @param user the authenticated user
     */
    void deleteTodo(Long id, User user);

    /**
     * Toggle the completed status of a todo.
     *
     * @param id the todo ID
     * @param user the authenticated user
     * @return the updated todo response
     */
    TodoResponse toggleCompleted(Long id, User user);
}
