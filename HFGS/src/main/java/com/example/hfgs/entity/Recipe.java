package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 食谱
 */
@Entity
@Table(name = "recipe")
@Data
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "meal_type", length = 20)
    private String mealType; // 早餐、午餐、晚餐、加餐

    @Column(name = "diet_type", length = 50)
    private String dietType; // 低脂、高蛋白、素食、控糖，逗号分隔

    @Column(name = "cook_time")
    private Integer cookTime; // 烹饪时间(分钟)

    @Column(length = 20)
    private String difficulty; // 简单、中等、困难

    @Column(length = 500)
    private String ingredients; // 食材清单JSON或文本：名称+用量

    @Column(length = 2000)
    private String steps; // 烹饪步骤，JSON或文本

    @Column(length = 500)
    private String imageUrl;

    private Float calorie;
    private Float protein;
    private Float fat;
    private Float carbohydrate;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "favorite_count")
    private Integer favoriteCount = 0;

    @Column(name = "like_count")
    private Integer likeCount = 0;

    @Column(name = "cook_count")
    private Integer cookCount = 0;

    @Column(name = "avg_rating")
    private Float avgRating;

    @Column(name = "status", length = 20)
    private String status = "APPROVED"; // APPROVED, PENDING, REJECTED
}
