package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_recipe_rating", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "recipe_id"}))
@Data
public class UserRecipeRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "recipe_id", nullable = false)
    private Integer recipeId;

    @Column(nullable = false)
    private Integer rating; // 1-5
}
