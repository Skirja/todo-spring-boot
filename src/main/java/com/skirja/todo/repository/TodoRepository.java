package com.skirja.todo.repository;

import com.skirja.todo.entity.Priority;
import com.skirja.todo.entity.Todo;
import com.skirja.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByUserOrderByCreatedAtDesc(User user);

    List<Todo> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Filter by user and category
    List<Todo> findByUserAndCategoryOrderByCreatedAtDesc(User user, com.skirja.todo.entity.Category category);

    // Filter by user and priority
    List<Todo> findByUserAndPriorityOrderByCreatedAtDesc(User user, Priority priority);

    // Filter by user and completed status
    List<Todo> findByUserAndCompletedOrderByCreatedAtDesc(User user, Boolean completed);

    // Combined filters
    @Query("SELECT t FROM Todo t WHERE t.user = :user " +
            "AND (:category IS NULL OR t.category = :category) " +
            "AND (:priority IS NULL OR t.priority = :priority) " +
            "AND (:completed IS NULL OR t.completed = :completed) " +
            "ORDER BY t.createdAt DESC")
    List<Todo> findByFilters(@Param("user") User user,
                             @Param("category") com.skirja.todo.entity.Category category,
                             @Param("priority") Priority priority,
                             @Param("completed") Boolean completed);

    @Query("SELECT t FROM Todo t WHERE t.user = :user " +
            "AND (:category IS NULL OR t.category = :category) " +
            "AND (:priority IS NULL OR t.priority = :priority) " +
            "AND (:completed IS NULL OR t.completed = :completed) " +
            "ORDER BY CASE " +
            "  WHEN :sortBy = 'priority' THEN t.priority " +
            "  WHEN :sortBy = 'dueDate' THEN t.dueDate " +
            "  ELSE t.createdAt " +
            "END DESC")
    List<Todo> findByFiltersWithSort(@Param("user") User user,
                                     @Param("category") com.skirja.todo.entity.Category category,
                                     @Param("priority") Priority priority,
                                     @Param("completed") Boolean completed,
                                     @Param("sortBy") String sortBy);

    long countByUserAndCompleted(User user, Boolean completed);
}
