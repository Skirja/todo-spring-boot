package com.skirja.todo.service;

import com.skirja.todo.entity.User;

/**
 * Service interface for User operations.
 * Handles user registration, login, and retrieval.
 */
public interface UserService {

    /**
     * Register a new user.
     *
     * @param username the username
     * @param email the email
     * @param password the plain text password
     * @return the created user
     */
    User register(String username, String email, String password);

    /**
     * Login a user and generate JWT token.
     *
     * @param username the username
     * @param password the plain text password
     * @return the JWT token
     */
    String login(String username, String password);

    /**
     * Get the current user by username.
     *
     * @param username the username
     * @return the user
     */
    User getCurrentUser(String username);

    /**
     * Get a user by ID.
     *
     * @param id the user ID
     * @return the user
     */
    User getUserById(Long id);
}
