package com.example.hfgs.dto;

import lombok.Data;

import java.util.List;

@Data
public class DietPlanUpdateRequest {

    private List<DietPlanItemRequest> items;

    @Data
    public static class DietPlanItemRequest {
        private Integer foodId;
        private Float quantity;
        private String mealType;
    }
}
