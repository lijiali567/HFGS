package com.example.hfgs.service;

import com.example.hfgs.entity.Recipe;
import com.example.hfgs.entity.UserRecipeFavorite;
import com.example.hfgs.entity.UserRecipeRating;
import com.example.hfgs.repository.RecipeRepository;
import com.example.hfgs.repository.UserRecipeFavoriteRepository;
import com.example.hfgs.repository.UserRecipeRatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final UserRecipeFavoriteRepository favoriteRepository;
    private final UserRecipeRatingRepository ratingRepository;

    public Page<Recipe> search(String keyword, String mealType, String dietType, Integer page, Integer size) {
        PageRequest pr = PageRequest.of(page, size);
        if (keyword != null && !keyword.isBlank()) {
            return recipeRepository.searchByKeyword(keyword, pr);
        }
        Page<Recipe> result = recipeRepository.findByStatus("APPROVED", pr);
        return result;
    }

    public Optional<Recipe> getById(Integer id) {
        return recipeRepository.findById(id);
    }

    @Transactional
    public Recipe incrementView(Integer id) {
        Recipe r = recipeRepository.findById(id).orElseThrow(() -> new RuntimeException("食谱不存在"));
        r.setViewCount((r.getViewCount() == null ? 0 : r.getViewCount()) + 1);
        return recipeRepository.save(r);
    }

    @Transactional
    public boolean toggleFavorite(Integer userId, Integer recipeId) {
        var opt = favoriteRepository.findByUserIdAndRecipeId(userId, recipeId);
        if (opt.isPresent()) {
            favoriteRepository.delete(opt.get());
            Recipe r = recipeRepository.findById(recipeId).orElse(null);
            if (r != null && r.getFavoriteCount() != null && r.getFavoriteCount() > 0) {
                r.setFavoriteCount(r.getFavoriteCount() - 1);
                recipeRepository.save(r);
            }
            return false;
        } else {
            UserRecipeFavorite f = new UserRecipeFavorite();
            f.setUserId(userId);
            f.setRecipeId(recipeId);
            favoriteRepository.save(f);
            Recipe r = recipeRepository.findById(recipeId).orElseThrow();
            r.setFavoriteCount((r.getFavoriteCount() == null ? 0 : r.getFavoriteCount()) + 1);
            recipeRepository.save(r);
            return true;
        }
    }

    public boolean isFavorited(Integer userId, Integer recipeId) {
        return favoriteRepository.existsByUserIdAndRecipeId(userId, recipeId);
    }

    /** 当前用户收藏的食谱（已通过审核），新收藏在前 */
    public List<Recipe> listFavoriteRecipes(Integer userId) {
        List<UserRecipeFavorite> favs = favoriteRepository.findByUserIdOrderByIdDesc(userId);
        List<Recipe> out = new ArrayList<>();
        for (UserRecipeFavorite f : favs) {
            recipeRepository.findById(f.getRecipeId()).ifPresent(r -> {
                if ("APPROVED".equals(r.getStatus())) {
                    out.add(r);
                }
            });
        }
        return out;
    }

    @Transactional
    public void rate(Integer userId, Integer recipeId, Integer rating) {
        if (rating < 1 || rating > 5) throw new RuntimeException("评分需在1-5之间");
        var opt = ratingRepository.findByUserIdAndRecipeId(userId, recipeId);
        UserRecipeRating r;
        if (opt.isPresent()) {
            r = opt.get();
            r.setRating(rating);
        } else {
            r = new UserRecipeRating();
            r.setUserId(userId);
            r.setRecipeId(recipeId);
            r.setRating(rating);
        }
        ratingRepository.save(r);
        Double avg = ratingRepository.getAvgRatingByRecipeId(recipeId);
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow();
        recipe.setAvgRating(avg != null ? avg.floatValue() : null);
        recipeRepository.save(recipe);
    }

    public Integer getUserRating(Integer userId, Integer recipeId) {
        return ratingRepository.findByUserIdAndRecipeId(userId, recipeId)
            .map(UserRecipeRating::getRating)
            .orElse(null);
    }

    public Recipe save(Recipe recipe) {
        return recipeRepository.save(recipe);
    }

    public void delete(Integer id) {
        recipeRepository.deleteById(id);
    }
}
