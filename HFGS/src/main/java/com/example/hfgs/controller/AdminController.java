package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.Food;
import com.example.hfgs.entity.Recipe;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.FoodService;
import com.example.hfgs.service.RecipeService;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final FoodService foodService;
    private final RecipeService recipeService;

    @GetMapping("/users")
    public ApiResponse<List<User>> listUsers() {
        return ApiResponse.success(userService.getAllUsers());
    }

    @PostMapping("/users")
    public ApiResponse<User> createUser(@RequestBody User user) {
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new RuntimeException("密码不能为空");
        }
        return ApiResponse.success(userService.createUser(user, user.getPassword()));
    }

    @PutMapping("/users/{id}")
    public ApiResponse<User> updateUser(@PathVariable Integer id, @RequestBody User user) {
        return ApiResponse.success(userService.updateUserBasic(id, user));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> setUserStatus(@PathVariable Integer id, @RequestParam String status) {
        userService.setUserStatus(id, status);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/foods")
    public ApiResponse<List<Food>> listFoods(@RequestParam(required = false) String name,
                                            @RequestParam(required = false) String category) {
        return ApiResponse.success(foodService.searchByNameAndCategory(name, category));
    }

    @PostMapping("/foods")
    public ApiResponse<Food> addFood(@RequestBody Food food) {
        return ApiResponse.success(foodService.save(food));
    }

    @PutMapping("/foods/{id}")
    public ApiResponse<Food> updateFood(@PathVariable Integer id, @RequestBody Food food) {
        return ApiResponse.success(foodService.update(id, food));
    }

    @DeleteMapping("/foods/{id}")
    public ApiResponse<Void> deleteFood(@PathVariable Integer id) {
        foodService.delete(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/recipes")
    public ApiResponse<Page<Recipe>> listRecipes(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(recipeService.search(null, null, null, page, size));
    }

    @PostMapping("/recipes")
    public ApiResponse<Recipe> addRecipe(@RequestBody Recipe recipe) {
        recipe.setStatus("APPROVED");
        return ApiResponse.success(recipeService.save(recipe));
    }

    @PutMapping("/recipes/{id}")
    public ApiResponse<Recipe> updateRecipe(@PathVariable Integer id, @RequestBody Recipe recipe) {
        Recipe existing = recipeService.getById(id).orElseThrow(() -> new RuntimeException("食谱不存在"));
        recipe.setId(id);
        recipe.setViewCount(existing.getViewCount());
        recipe.setFavoriteCount(existing.getFavoriteCount());
        recipe.setLikeCount(existing.getLikeCount());
        recipe.setCookCount(existing.getCookCount());
        recipe.setAvgRating(existing.getAvgRating());
        return ApiResponse.success(recipeService.save(recipe));
    }

    @DeleteMapping("/recipes/{id}")
    public ApiResponse<Void> deleteRecipe(@PathVariable Integer id) {
        recipeService.delete(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/recipes/{id}/image")
    public ApiResponse<String> uploadRecipeImage(@PathVariable Integer id,
                                                    @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("图片文件不能为空");
        }

        Recipe recipe = recipeService.getById(id)
            .orElseThrow(() -> new RuntimeException("食谱不存在"));

        try {
            Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            }

            String filename = UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename);
            file.transferTo(target);

            String imageUrl = "/uploads/" + filename;
            recipe.setImageUrl(imageUrl);
            recipeService.save(recipe);

            return ApiResponse.success(imageUrl);
        } catch (Exception e) {
            throw new RuntimeException("图片上传失败: " + e.getMessage(), e);
        }
    }
}
