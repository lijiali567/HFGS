package com.example.hfgs.service;

import com.example.hfgs.entity.Food;
import com.example.hfgs.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final FoodRepository foodRepository;

    public List<Food> findAll() {
        return foodRepository.findAll();
    }

    public List<Food> searchByName(String name) {
        return searchByNameAndCategory(name, null);
    }

    public List<Food> searchByNameAndCategory(String name, String category) {
        if (name != null && !name.isBlank()) {
            return foodRepository.findByNameContaining(name);
        }
        if (category != null && !category.isBlank()) {
            return foodRepository.findByCategory(category);
        }
        return foodRepository.findAll();
    }

    public Food getById(Integer id) {
        return foodRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("食物不存在"));
    }

    public Food save(Food food) {
        return foodRepository.save(food);
    }

    public Food update(Integer id, Food food) {
        Food existing = getById(id);
        existing.setName(food.getName());
        existing.setCalorie(food.getCalorie());
        existing.setProtein(food.getProtein());
        existing.setFat(food.getFat());
        existing.setCarbohydrate(food.getCarbohydrate());
        if (food.getCategory() != null) {
            existing.setCategory(food.getCategory());
        }
        return foodRepository.save(existing);
    }

    public void delete(Integer id) {
        foodRepository.deleteById(id);
    }
}
