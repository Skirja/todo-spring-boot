package com.skirja.todo.controller;

import com.skirja.todo.dto.TodoRequest;
import com.skirja.todo.dto.TodoResponse;
import com.skirja.todo.entity.Category;
import com.skirja.todo.entity.Priority;
import com.skirja.todo.entity.Todo;
import com.skirja.todo.entity.User;
import com.skirja.todo.exception.ResourceNotFoundException;
import com.skirja.todo.repository.CategoryRepository;
import com.skirja.todo.repository.TodoRepository;
import com.skirja.todo.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for todo operations.
 * Handles CRUD operations for todos and filtering/sorting capabilities.
 */
@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoRepository todoRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Autowired
    public TodoController(TodoRepository todoRepository,
                          CategoryRepository categoryRepository,
                          UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get the currently authenticated user from security context.
     *
     * @return the authenticated User
     */
    private User getAuthenticatedUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    /**
     * Test endpoint to verify controller is working.
     */
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("TodoController is working!");
    }

    /**
     * Convert Todo entity to TodoResponse DTO.
     *
     * @param todo the Todo entity
     * @return TodoResponse DTO
     */
    private TodoResponse mapToResponse(Todo todo) {
        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .priority(todo.getPriority().name())
                .dueDate(todo.getDueDate())
                .completed(todo.getCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .categoryId(todo.getCategory() != null ? todo.getCategory().getId() : null)
                .categoryName(todo.getCategory() != null ? todo.getCategory().getName() : null)
                .build();
    }

    /**
     * Create a new todo.
     *
     * @param todoRequest the todo request containing todo details
     * @return ResponseEntity with TodoResponse of the created todo
     */
    @PostMapping("/")
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody TodoRequest todoRequest) {
        User user = getAuthenticatedUser();

        // Find category if provided
        Category category = null;
        if (todoRequest.getCategoryId() != null) {
            category = categoryRepository.findById(todoRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", todoRequest.getCategoryId()));

            // Verify category belongs to user
            if (!category.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
        }

        // Parse priority
        Priority priority = todoRequest.getPriority() != null
                ? Priority.valueOf(todoRequest.getPriority())
                : Priority.MEDIUM;

        // Create todo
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

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(savedTodo));
    }

    /**
     * List todos with optional filtering and sorting.
     *
     * @param categoryId optional category ID to filter by
     * @param priority optional priority to filter by
     * @param completed optional completed status to filter by
     * @param sortBy optional sort field (createdAt, priority, dueDate)
     * @return ResponseEntity with list of TodoResponse
     */
    @GetMapping("/")
    public ResponseEntity<List<TodoResponse>> listTodos(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy) {

        User user = getAuthenticatedUser();

        // Get category if provided
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId).orElse(null);
        }

        // Parse priority if provided
        Priority priorityEnum = null;
        if (priority != null) {
            priorityEnum = Priority.valueOf(priority);
        }

        // Fetch todos with filters and sorting
        List<Todo> todos;
        if (sortBy.equals("priority") || sortBy.equals("dueDate")) {
            todos = todoRepository.findByFiltersWithSort(user, category, priorityEnum, completed, sortBy);
        } else {
            todos = todoRepository.findByFilters(user, category, priorityEnum, completed);
        }

        // Convert to response DTOs
        List<TodoResponse> responses = todos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * Get a todo by ID.
     *
     * @param id the todo ID
     * @return ResponseEntity with TodoResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id) {
        User user = getAuthenticatedUser();

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Verify todo belongs to user
        if (!todo.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        return ResponseEntity.ok(mapToResponse(todo));
    }

    /**
     * Update a todo.
     *
     * @param id the todo ID
     * @param todoRequest the updated todo details
     * @return ResponseEntity with TodoResponse of the updated todo
     */
    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest todoRequest) {

        User user = getAuthenticatedUser();

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Verify todo belongs to user
        if (!todo.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        // Find category if provided
        Category category = null;
        if (todoRequest.getCategoryId() != null) {
            category = categoryRepository.findById(todoRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", todoRequest.getCategoryId()));

            // Verify category belongs to user
            if (!category.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
        }

        // Update todo fields
        todo.setTitle(todoRequest.getTitle());
        todo.setDescription(todoRequest.getDescription());
        if (todoRequest.getPriority() != null) {
            todo.setPriority(Priority.valueOf(todoRequest.getPriority()));
        }
        todo.setDueDate(todoRequest.getDueDate());
        todo.setCategory(category);

        Todo updatedTodo = todoRepository.save(todo);

        return ResponseEntity.ok(mapToResponse(updatedTodo));
    }

    /**
     * Delete a todo.
     *
     * @param id the todo ID
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        User user = getAuthenticatedUser();

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Verify todo belongs to user
        if (!todo.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        todoRepository.delete(todo);

        return ResponseEntity.noContent().build();
    }

    /**
     * Toggle the completed status of a todo.
     *
     * @param id the todo ID
     * @return ResponseEntity with TodoResponse of the updated todo
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<TodoResponse> toggleTodoCompleted(@PathVariable Long id) {
        User user = getAuthenticatedUser();

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        // Verify todo belongs to user
        if (!todo.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        // Toggle completed status
        todo.setCompleted(!todo.getCompleted());

        Todo updatedTodo = todoRepository.save(todo);

        return ResponseEntity.ok(mapToResponse(updatedTodo));
    }
}
