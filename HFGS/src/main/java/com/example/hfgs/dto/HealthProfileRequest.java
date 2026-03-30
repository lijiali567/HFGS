package com.example.hfgs.dto;

import lombok.Data;

@Data
public class HealthProfileRequest {

    private String healthGoal; // 减肥、增肌、维持、控糖
    private String allergyIngredients; // 过敏食材，逗号分隔
    private String chronicDiseases; // 糖尿病、高血压等，逗号分隔
    private String tastePreference; // 清淡、微辣、重辣
    private String ingredientPreference; // 食材偏好，逗号分隔
}
