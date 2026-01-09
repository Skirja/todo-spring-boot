package com.skirja.todo.service;

import com.skirja.todo.dto.CategoryRequest;
import com.skirja.todo.dto.CategoryResponse;
import com.skirja.todo.entity.User;

import java.util.List;

/**
 * Service interface for Category operations.
 * Handles CRUD operations for categories.
 */
public interface CategoryService {

    /**
     * Create a new category.
     *
     * @param categoryRequest the category request data
     * @param user the authenticated user
     * @return the created category response
     */
    CategoryResponse createCategory(CategoryRequest categoryRequest, User user);

    /**
     * Get all categories for a user.
     *
     * @param user the authenticated user
     * @return list of category responses
     */
    List<CategoryResponse> getCategories(User user);

    /**
     * Update a category.
     *
     * @param id the category ID
     * @param categoryRequest the category request data
     * @param user the authenticated user
     * @return the updated category response
     */
    CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest, User user);

    /**
     * Delete a category.
     *
     * @param id the category ID
     * @param user the authenticated user
     */
    void deleteCategory(Long id, User user);
}
