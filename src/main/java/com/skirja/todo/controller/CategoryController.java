package com.skirja.todo.controller;

import com.skirja.todo.dto.CategoryRequest;
import com.skirja.todo.dto.CategoryResponse;
import com.skirja.todo.entity.Category;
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
 * REST controller for category operations.
 * Handles CRUD operations for categories.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    @Autowired
    public CategoryController(CategoryRepository categoryRepository,
                              TodoRepository todoRepository,
                              UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.todoRepository = todoRepository;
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
        return ResponseEntity.ok("CategoryController is working!");
    }

    /**
     * Convert Category entity to CategoryResponse DTO.
     *
     * @param category the Category entity
     * @return CategoryResponse DTO
     */
    private CategoryResponse mapToResponse(Category category) {
        // Count todos for this category
        int todoCount = (int) category.getTodos().stream()
                .filter(todo -> !todo.getCompleted())
                .count();

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .todoCount(todoCount)
                .build();
    }

    /**
     * Create a new category.
     *
     * @param categoryRequest the category request containing category details
     * @return ResponseEntity with CategoryResponse of the created category
     */
    @PostMapping("/")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        User user = getAuthenticatedUser();

        // Check if category name already exists for this user
        if (categoryRepository.existsByUserAndName(user, categoryRequest.getName())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(null);
        }

        // Create category
        Category category = Category.builder()
                .name(categoryRequest.getName())
                .color(categoryRequest.getColor())
                .user(user)
                .build();

        Category savedCategory = categoryRepository.save(category);

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(savedCategory));
    }

    /**
     * List all categories for the authenticated user.
     *
     * @return ResponseEntity with list of CategoryResponse
     */
    @GetMapping("/")
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        User user = getAuthenticatedUser();

        List<Category> categories = categoryRepository.findByUserOrderByCreatedAtDesc(user);

        // Convert to response DTOs
        List<CategoryResponse> responses = categories.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * Update a category.
     *
     * @param id the category ID
     * @param categoryRequest the updated category details
     * @return ResponseEntity with CategoryResponse of the updated category
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest categoryRequest) {

        User user = getAuthenticatedUser();

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Verify category belongs to user
        if (!category.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        // Check if new name conflicts with existing category for this user
        if (!category.getName().equals(categoryRequest.getName()) &&
                categoryRepository.existsByUserAndName(user, categoryRequest.getName())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(null);
        }

        // Update category fields
        category.setName(categoryRequest.getName());
        category.setColor(categoryRequest.getColor());

        Category updatedCategory = categoryRepository.save(category);

        return ResponseEntity.ok(mapToResponse(updatedCategory));
    }

    /**
     * Delete a category.
     *
     * @param id the category ID
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        User user = getAuthenticatedUser();

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Verify category belongs to user
        if (!category.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Unlink todos from this category (set category to null)
        List<Todo> todos = todoRepository.findByUserAndCategoryOrderByCreatedAtDesc(user, category);
        todos.forEach(todo -> todo.setCategory(null));
        todoRepository.saveAll(todos);

        // Delete the category
        categoryRepository.delete(category);

        return ResponseEntity.noContent().build();
    }
}
