package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 健康档案扩展信息
 */
@Entity
@Table(name = "health_profile")
@Data
public class HealthProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Integer userId;

    @Column(name = "health_goal", length = 20)
    private String healthGoal; // 减肥、增肌、维持、控糖

    @Column(name = "allergy_ingredients", length = 500)
    private String allergyIngredients; // 过敏食材，逗号分隔

    @Column(name = "chronic_diseases", length = 200)
    private String chronicDiseases; // 慢性疾病，逗号分隔：糖尿病、高血压等

    @Column(name = "taste_preference", length = 50)
    private String tastePreference; // 清淡、微辣、重辣

    @Column(name = "ingredient_preference", length = 500)
    private String ingredientPreference; // 食材偏好，逗号分隔
}
