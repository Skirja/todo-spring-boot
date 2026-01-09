package com.skirja.todo.service.impl;

import com.skirja.todo.dto.TodoRequest;
import com.skirja.todo.dto.TodoResponse;
import com.skirja.todo.entity.Category;
import com.skirja.todo.entity.Priority;
import com.skirja.todo.entity.Todo;
import com.skirja.todo.entity.User;
import com.skirja.todo.exception.ResourceNotFoundException;
import com.skirja.todo.repository.CategoryRepository;
import com.skirja.todo.repository.TodoRepository;
import com.skirja.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of TodoService.
 * Handles CRUD operations for todos with filtering and sorting.
 */
@Service
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public TodoServiceImpl(TodoRepository todoRepository, 
                          CategoryRepository categoryRepository) {
        this.todoRepository = todoRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public TodoResponse createTodo(TodoRequest todoRequest, User user) {
        // Convert priority string to enum
        Priority priority = todoRequest.getPriority() != null 
                ? Priority.valueOf(todoRequest.getPriority()) 
                : Priority.MEDIUM;

        // Find category if provided
        Category category = null;
        if (todoRequest.getCategoryId() != null) {
            category = categoryRepository.findById(todoRequest.getCategoryId())
                    .orElse(null);
        }

        // Build todo entity
        Todo todo = Todo.builder()
                .title(todoRequest.getTitle())
                .description(todoRequest.getDescription())
                .priority(priority)
                .dueDate(todoRequest.getDueDate())
                .completed(false)
                .user(user)
                .category(category)
                .build();

        Todo savedTodo = todoRepository.save(todo);
        return mapToResponse(savedTodo);
    }

    @Override
    public List<TodoResponse> getTodos(User user, Category category, Priority priority, 
                                      Boolean completed, String sortBy) {
        List<Todo> todos;

        // Use the appropriate query based on parameters
        if (sortBy != null && !sortBy.isEmpty()) {
            todos = todoRepository.findByFiltersWithSort(user, category, priority, completed, sortBy);
        } else {
            todos = todoRepository.findByFilters(user, category, priority, completed);
        }

        return todos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TodoResponse getTodoById(Long id, User user) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Check ownership
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to access this todo");
        }

        return mapToResponse(todo);
    }

    @Override
    @Transactional
    public TodoResponse updateTodo(Long id, TodoRequest todoRequest, User user) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Check ownership
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to update this todo");
        }

        // Update fields
        todo.setTitle(todoRequest.getTitle());
        todo.setDescription(todoRequest.getDescription());

        if (todoRequest.getPriority() != null) {
            todo.setPriority(Priority.valueOf(todoRequest.getPriority()));
        }

        todo.setDueDate(todoRequest.getDueDate());

        // Update category if provided
        if (todoRequest.getCategoryId() != null) {
            Category category = categoryRepository.findById(todoRequest.getCategoryId())
                    .orElse(null);
            todo.setCategory(category);
        } else {
            todo.setCategory(null);
        }

        Todo updatedTodo = todoRepository.save(todo);
        return mapToResponse(updatedTodo);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id, User user) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Check ownership
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to delete this todo");
        }

        todoRepository.delete(todo);
    }

    @Override
    @Transactional
    public TodoResponse toggleCompleted(Long id, User user) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Check ownership
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to update this todo");
        }

        // Toggle completed status
        todo.setCompleted(!todo.getCompleted());

        Todo updatedTodo = todoRepository.save(todo);
        return mapToResponse(updatedTodo);
    }

    /**
     * Map Todo entity to TodoResponse DTO.
     *
     * @param todo the todo entity
     * @return the todo response DTO
     */
    private TodoResponse mapToResponse(Todo todo) {
        TodoResponse.TodoResponseBuilder builder = TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .priority(todo.getPriority().name())
                .dueDate(todo.getDueDate())
                .completed(todo.getCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt());

        // Add category info if present
        if (todo.getCategory() != null) {
            builder.categoryId(todo.getCategory().getId())
                    .categoryName(todo.getCategory().getName());
        }

        return builder.build();
    }
}
