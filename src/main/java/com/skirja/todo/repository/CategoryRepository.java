package com.skirja.todo.repository;

import com.skirja.todo.entity.Category;
import com.skirja.todo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserOrderByCreatedAtDesc(User user);

    List<Category> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUserAndName(User user, String name);

    boolean existsByUserIdAndName(Long userId, String name);
}
