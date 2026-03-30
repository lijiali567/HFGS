package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 饮食打卡记录
 */
@Entity
@Table(name = "diet_check_in")
@Data
public class DietCheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 20)
    private String mealType; // 早餐、午餐、晚餐、加餐

    @Column(name = "food_or_recipe", length = 200)
    private String foodOrRecipe; // 食物/食谱名称

    @Column(name = "food_id")
    private Integer foodId;

    @Column(name = "recipe_id")
    private Integer recipeId;

    private Float quantity; // 克数或份量

    private Float calorie;
    private Float protein;
    private Float fat;
    private Float carbohydrate;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
