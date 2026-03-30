package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.Food;
import com.example.hfgs.service.FoodService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
public class FoodController {

    private final FoodService foodService;

    @GetMapping("/list")
    public ApiResponse<List<Food>> list(@RequestParam(required = false) String name) {
        return ApiResponse.success(foodService.searchByName(name));
    }

    @GetMapping("/{id}")
    public ApiResponse<Food> getById(@PathVariable Integer id) {
        return ApiResponse.success(foodService.getById(id));
    }
}
