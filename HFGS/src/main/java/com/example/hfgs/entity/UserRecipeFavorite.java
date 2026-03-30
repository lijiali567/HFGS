package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_recipe_favorite", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "recipe_id"}))
@Data
public class UserRecipeFavorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "recipe_id", nullable = false)
    private Integer recipeId;
}
