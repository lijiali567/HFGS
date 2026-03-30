package com.example.hfgs.service;

import com.example.hfgs.entity.DietCheckIn;
import com.example.hfgs.entity.Food;
import com.example.hfgs.repository.DietCheckInRepository;
import com.example.hfgs.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DietCheckInService {

    private final DietCheckInRepository checkInRepository;
    private final FoodRepository foodRepository;
    private final DailyIntakeService dailyIntakeService;

    public DietCheckIn addCheckIn(Integer userId, LocalDate date, String mealType, Integer foodId, Float quantity) {
        Food food = foodRepository.findById(foodId).orElseThrow(() -> new RuntimeException("食物不存在"));
        float ratio = (quantity != null ? quantity : 100) / 100f;
        DietCheckIn c = new DietCheckIn();
        c.setUserId(userId);
        c.setDate(date);
        c.setMealType(mealType);
        c.setFoodOrRecipe(food.getName());
        c.setFoodId(foodId);
        c.setQuantity(quantity != null ? quantity : 100f);
        c.setCalorie(food.getCalorie() * ratio);
        c.setProtein(food.getProtein() * ratio);
        c.setFat(food.getFat() * ratio);
        c.setCarbohydrate(food.getCarbohydrate() * ratio);
        checkInRepository.save(c);
        dailyIntakeService.recalculateFromCheckIn(userId, date);
        return c;
    }

    public DietCheckIn addCustomCheckIn(Integer userId, LocalDate date, String mealType, String name,
                                         Float calorie, Float protein, Float fat, Float carb) {
        DietCheckIn c = new DietCheckIn();
        c.setUserId(userId);
        c.setDate(date);
        c.setMealType(mealType);
        c.setFoodOrRecipe(name);
        c.setCalorie(calorie != null ? calorie : 0f);
        c.setProtein(protein != null ? protein : 0f);
        c.setFat(fat != null ? fat : 0f);
        c.setCarbohydrate(carb != null ? carb : 0f);
        c.setQuantity(100f);
        checkInRepository.save(c);
        dailyIntakeService.recalculateFromCheckIn(userId, date);
        return c;
    }

    public List<DietCheckIn> getByDate(Integer userId, LocalDate date) {
        return checkInRepository.findByUserIdAndDate(userId, date);
    }

    public List<DietCheckIn> getBetween(Integer userId, LocalDate start, LocalDate end) {
        return checkInRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end);
    }

    public void deleteCheckIn(Integer id, Integer userId) {
        DietCheckIn c = checkInRepository.findById(id).orElseThrow(() -> new RuntimeException("记录不存在"));
        if (!c.getUserId().equals(userId)) throw new RuntimeException("无权限");
        checkInRepository.delete(c);
        dailyIntakeService.recalculateFromCheckIn(userId, c.getDate());
    }

    /**
     * 计算实际摄入与计划偏差，超过20%返回true
     */
    public boolean checkDeviation(Integer userId, LocalDate date, Float planCalorie) {
        if (planCalorie == null || planCalorie <= 0) return false;
        var list = checkInRepository.findByUserIdAndDate(userId, date);
        float actual = list.stream().map(c -> c.getCalorie() != null ? c.getCalorie() : 0).reduce(0f, Float::sum);
        float deviation = Math.abs(actual - planCalorie) / planCalorie;
        return deviation > 0.2f;
    }
}
