package com.example.hfgs.repository;

import com.example.hfgs.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Integer> {

    List<Food> findByNameContaining(String name);

    List<Food> findByCategory(String category);
}
