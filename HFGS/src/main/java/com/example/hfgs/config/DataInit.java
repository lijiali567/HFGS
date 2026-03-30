package com.example.hfgs.config;

import com.example.hfgs.entity.Food;
import com.example.hfgs.entity.Recipe;
import com.example.hfgs.entity.User;
import com.example.hfgs.repository.FoodRepository;
import com.example.hfgs.repository.RecipeRepository;
import com.example.hfgs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final RecipeRepository recipeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setStatus("ACTIVE");
            admin.setHeight(175f);
            admin.setWeight(70f);
            admin.setAge(30);
            admin.setGender("男");
            admin.setActivityLevel("中度");
            userRepository.save(admin);
        }

        if (foodRepository.count() == 0) {
            List<Food> foods = List.of(
                createFood("米饭", 116f, 2.6f, 0.3f, 25.6f, "主食"),
                createFood("鸡胸肉", 133f, 31f, 3.6f, 0f, "肉类"),
                createFood("鸡蛋", 155f, 13f, 11f, 1.1f, "蛋奶"),
                createFood("西兰花", 34f, 2.8f, 0.4f, 7f, "蔬菜"),
                createFood("燕麦", 389f, 16.9f, 6.9f, 66.3f, "主食"),
                createFood("香蕉", 89f, 1.1f, 0.3f, 22.8f, "水果"),
                createFood("苹果", 52f, 0.3f, 0.2f, 13.8f, "水果"),
                createFood("牛奶", 42f, 3.4f, 1f, 4.8f, "蛋奶"),
                createFood("牛肉", 250f, 26f, 15f, 0f, "肉类"),
                createFood("三文鱼", 208f, 20f, 13f, 0f, "肉类"),
                createFood("豆腐", 76f, 8.1f, 4.2f, 1.9f, "豆制品"),
                createFood("红薯", 86f, 1.6f, 0.1f, 20.1f, "主食"),
                createFood("菠菜", 23f, 2.9f, 0.4f, 3.6f, "蔬菜"),
                createFood("全麦面包", 247f, 13.4f, 3.4f, 41.3f, "主食"),
                createFood("酸奶", 59f, 10f, 0.4f, 3.6f, "蛋奶")
            );
            foodRepository.saveAll(foods);
        }

        // 扩充食谱库：让系统开箱即用，同时便于后续管理员上传食谱图片后，在饮食计划中自动映射展示
        if (recipeRepository.count() < 40) {
            List<RecipeSeed> seeds = List.of(
                new RecipeSeed("水煮鸡胸肉", "午餐", "高蛋白", 15, "简单", 200f, 45f, 5f, 2f, "鸡胸肉"),
                new RecipeSeed("燕麦牛奶", "早餐", "低脂", 5, "简单", 150f, 8f, 4f, 20f, "燕麦", "牛奶"),
                new RecipeSeed("清炒西兰花", "晚餐", "素食,低脂", 10, "简单", 80f, 5f, 2f, 10f, "西兰花"),
                new RecipeSeed("番茄炒蛋", "午餐", "高蛋白", 15, "简单", 180f, 12f, 10f, 8f, "鸡蛋", "番茄"),
                // 由于食材库未提供“番茄”，这里会在 ingredients 映射时退化为占位效果；不影响系统运行
                new RecipeSeed("红薯粥", "早餐", "控糖", 30, "中等", 120f, 2f, 0.5f, 28f, "红薯", "米饭"),
                new RecipeSeed("鸡胸肉沙拉", "晚餐", "低脂", 15, "简单", 210f, 35f, 6f, 22f, "鸡胸肉", "西兰花"),
                new RecipeSeed("三文鱼蒸蔬菜", "午餐", "高蛋白", 20, "中等", 260f, 30f, 9f, 25f, "三文鱼", "菠菜"),
                new RecipeSeed("牛肉青椒拌饭", "午餐", "高蛋白", 25, "中等", 320f, 28f, 12f, 40f, "牛肉", "米饭"),
                new RecipeSeed("豆腐蔬菜煲", "晚餐", "素食,低脂", 25, "中等", 190f, 18f, 6f, 20f, "豆腐", "西兰花", "菠菜"),
                new RecipeSeed("酸奶水果碗", "早餐", "低脂", 5, "简单", 140f, 6f, 2f, 18f, "酸奶", "香蕉", "苹果"),
                new RecipeSeed("全麦面包鸡蛋早餐", "早餐", "高蛋白", 10, "简单", 200f, 12f, 6f, 20f, "全麦面包", "鸡蛋"),
                new RecipeSeed("西兰花牛肉盖饭", "午餐", "控糖", 30, "中等", 290f, 26f, 10f, 28f, "牛肉", "西兰花", "米饭"),
                new RecipeSeed("菠菜鸡蛋汤", "加餐", "维持", 12, "简单", 95f, 6f, 4f, 6f, "菠菜", "鸡蛋"),
                new RecipeSeed("香蕉燕麦奶昔", "加餐", "低脂", 8, "简单", 180f, 7f, 3f, 25f, "香蕉", "燕麦", "牛奶"),
                new RecipeSeed("苹果酸奶拌燕麦", "加餐", "控糖", 6, "简单", 170f, 6f, 2f, 28f, "苹果", "酸奶", "燕麦"),
                new RecipeSeed("鸡胸肉炖豆腐", "晚餐", "高蛋白", 35, "中等", 240f, 40f, 8f, 12f, "鸡胸肉", "豆腐"),
                new RecipeSeed("西兰花鸡胸肉炒饭", "午餐", "控糖", 30, "中等", 330f, 35f, 11f, 35f, "鸡胸肉", "西兰花", "米饭"),
                new RecipeSeed("蒸三文鱼配菠菜", "晚餐", "高蛋白", 20, "简单", 240f, 28f, 9f, 10f, "三文鱼", "菠菜"),
                new RecipeSeed("红薯香蕉奶昔", "早餐", "控糖", 8, "简单", 190f, 3f, 2f, 32f, "红薯", "香蕉", "牛奶"),
                new RecipeSeed("豆腐西兰花拌菜", "晚餐", "素食,低脂", 15, "简单", 110f, 10f, 3f, 14f, "豆腐", "西兰花"),
                new RecipeSeed("燕麦牛奶烤香蕉", "早餐", "低脂", 20, "中等", 205f, 8f, 4f, 26f, "燕麦", "牛奶", "香蕉"),
                new RecipeSeed("鸡蛋西兰花早餐碗", "早餐", "维持", 15, "简单", 160f, 12f, 7f, 8f, "鸡蛋", "西兰花"),
                new RecipeSeed("全麦面包牛奶早餐", "早餐", "维持", 10, "简单", 180f, 6f, 3f, 22f, "全麦面包", "牛奶"),
                new RecipeSeed("酸奶莓果燕麦碗", "早餐", "低脂", 6, "简单", 170f, 6f, 2f, 26f, "酸奶", "燕麦", "香蕉"),
                new RecipeSeed("鸡胸肉西兰花卷", "午餐", "高蛋白", 20, "中等", 245f, 33f, 7f, 18f, "鸡胸肉", "西兰花"),
                new RecipeSeed("牛肉菠菜拌饭", "午餐", "高蛋白", 30, "中等", 310f, 26f, 12f, 38f, "牛肉", "菠菜", "米饭"),
                new RecipeSeed("豆腐菠菜鸡蛋羹", "加餐", "维持", 18, "简单", 120f, 10f, 4f, 8f, "豆腐", "菠菜", "鸡蛋")
            );

            for (RecipeSeed seed : seeds) {
                if (recipeRepository.count() >= 40) break;
                if (recipeRepository.existsByName(seed.name())) continue;
                recipeRepository.save(createRecipe(seed.name(), seed.mealType(), seed.dietType(), seed.cookTime(), seed.difficulty(),
                    seed.calorie(), seed.protein(), seed.fat(), seed.carbohydrate(), seed.ingredientFoodNames()));
            }
        }
    }

    private Food createFood(String name, float cal, float pro, float fat, float carb, String category) {
        Food f = new Food();
        f.setName(name);
        f.setCalorie(cal);
        f.setProtein(pro);
        f.setFat(fat);
        f.setCarbohydrate(carb);
        f.setCategory(category);
        return f;
    }

    private Recipe createRecipe(String name, String mealType, String dietType, int cookTime, String difficulty,
                                float cal, float pro, float fat, float carb, String... ingredientFoodNames) {
        Recipe r = new Recipe();
        r.setName(name);
        r.setMealType(mealType);
        r.setDietType(dietType);
        r.setCookTime(cookTime);
        r.setDifficulty(difficulty);
        if (ingredientFoodNames != null && ingredientFoodNames.length > 0) {
            String ingredientsJson = buildIngredientsJson(ingredientFoodNames);
            r.setIngredients(ingredientsJson);
        } else {
            r.setIngredients("[{\"name\":\"主料\",\"amount\":\"适量\"}]");
        }
        r.setSteps("[{\"step\":1,\"desc\":\"准备食材\"},{\"step\":2,\"desc\":\"烹饪\"}]");
        r.setCalorie(cal);
        r.setProtein(pro);
        r.setFat(fat);
        r.setCarbohydrate(carb);
        r.setStatus("APPROVED");
        return r;
    }

    private String buildIngredientsJson(String... ingredientFoodNames) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < ingredientFoodNames.length; i++) {
            String n = ingredientFoodNames[i];
            if (n == null) continue;
            if (sb.length() > 1) sb.append(',');
            sb.append("{\"name\":\"").append(escapeJson(n)).append("\",\"amount\":\"适量\"}");
        }
        sb.append(']');
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private record RecipeSeed(
        String name,
        String mealType,
        String dietType,
        int cookTime,
        String difficulty,
        float calorie,
        float protein,
        float fat,
        float carbohydrate,
        String... ingredientFoodNames
    ) {}
}
