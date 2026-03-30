package com.example.hfgs.repository;

import com.example.hfgs.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Integer> {

    List<Recipe> findByMealTypeAndStatus(String mealType, String status);

    List<Recipe> findByNameContainingAndStatus(String name, String status);

    @Query("SELECT r FROM Recipe r WHERE r.status = 'APPROVED' AND (r.name LIKE CONCAT('%', :keyword, '%') OR r.ingredients LIKE CONCAT('%', :keyword, '%'))")
    Page<Recipe> searchByKeyword(String keyword, Pageable pageable);

    Page<Recipe> findByStatus(String status, Pageable pageable);

    List<Recipe> findByStatus(String status);

    boolean existsByName(String name);
}
