package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.Recipe;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.RecipeService;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipe")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;
    private final UserService userService;

    @GetMapping("/search")
    public ApiResponse<Page<Recipe>> search(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String mealType,
                                            @RequestParam(required = false) String dietType,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(recipeService.search(keyword, mealType, dietType, page, size));
    }

    @GetMapping("/my-favorites")
    public ApiResponse<List<Recipe>> myFavorites(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(recipeService.listFavoriteRecipes(user.getId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getById(@PathVariable Integer id,
                                                    @AuthenticationPrincipal UserDetails userDetails) {
        Recipe r = recipeService.getById(id).orElseThrow(() -> new RuntimeException("食谱不存在"));
        recipeService.incrementView(id);
        Integer userId = userDetails != null ? userService.getByUsername(userDetails.getUsername()).getId() : null;
        boolean favorited = userId != null && recipeService.isFavorited(userId, id);
        Integer userRating = userId != null ? recipeService.getUserRating(userId, id) : null;
        Map<String, Object> map = new HashMap<>();
        map.put("recipe", r);
        map.put("favorited", favorited);
        map.put("userRating", userRating);
        return ApiResponse.success(map);
    }

    @PostMapping("/{id}/favorite")
    public ApiResponse<Boolean> toggleFavorite(@PathVariable Integer id,
                                                @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(recipeService.toggleFavorite(user.getId(), id));
    }

    @PostMapping("/{id}/rate")
    public ApiResponse<Void> rate(@PathVariable Integer id,
                                  @RequestParam(defaultValue = "5") int rating,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        recipeService.rate(user.getId(), id, rating);
        return ApiResponse.success(null);
    }
}
