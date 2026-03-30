package com.example.hfgs.repository;

import com.example.hfgs.entity.UserRecipeRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRecipeRatingRepository extends JpaRepository<UserRecipeRating, Integer> {

    Optional<UserRecipeRating> findByUserIdAndRecipeId(Integer userId, Integer recipeId);

    @Query("SELECT AVG(r.rating) FROM UserRecipeRating r WHERE r.recipeId = :recipeId")
    Double getAvgRatingByRecipeId(Integer recipeId);
}
