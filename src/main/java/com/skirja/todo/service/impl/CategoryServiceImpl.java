package com.skirja.todo.service.impl;

import com.skirja.todo.dto.CategoryRequest;
import com.skirja.todo.dto.CategoryResponse;
import com.skirja.todo.entity.Category;
import com.skirja.todo.entity.User;
import com.skirja.todo.exception.ResourceNotFoundException;
import com.skirja.todo.repository.CategoryRepository;
import com.skirja.todo.repository.TodoRepository;
import com.skirja.todo.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CategoryService.
 * Handles CRUD operations for categories.
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final TodoRepository todoRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository,
                              TodoRepository todoRepository) {
        this.categoryRepository = categoryRepository;
        this.todoRepository = todoRepository;
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest, User user) {
        // Check if category with same name already exists for this user
        if (categoryRepository.existsByUserAndName(user, categoryRequest.getName())) {
            throw new IllegalArgumentException("Category with name '" + 
                    categoryRequest.getName() + "' already exists");
        }

        // Build category entity
        Category category = Category.builder()
                .name(categoryRequest.getName())
                .color(categoryRequest.getColor())
                .user(user)
                .build();

        Category savedCategory = categoryRepository.save(category);
        return mapToResponse(savedCategory);
    }

    @Override
    public List<CategoryResponse> getCategories(User user) {
        List<Category> categories = categoryRepository.findByUserOrderByCreatedAtDesc(user);

        return categories.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest, User user) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Check ownership
        if (!category.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to update this category");
        }

        // Check if another category with the same name exists
        if (!category.getName().equals(categoryRequest.getName()) &&
                categoryRepository.existsByUserAndName(user, categoryRequest.getName())) {
            throw new IllegalArgumentException("Category with name '" + 
                    categoryRequest.getName() + "' already exists");
        }

        // Update fields
        category.setName(categoryRequest.getName());
        category.setColor(categoryRequest.getColor());

        Category updatedCategory = categoryRepository.save(category);
        return mapToResponse(updatedCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id, User user) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Check ownership
        if (!category.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You don't have permission to delete this category");
        }

        categoryRepository.delete(category);
    }

    /**
     * Map Category entity to CategoryResponse DTO.
     *
     * @param category the category entity
     * @return the category response DTO
     */
    private CategoryResponse mapToResponse(Category category) {
        // Count todos in this category
        int todoCount = (int) category.getTodos().size();

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .todoCount(todoCount)
                .build();
    }
}
