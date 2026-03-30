package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.DietCheckIn;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.DietCheckInService;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/check-in")
@RequiredArgsConstructor
public class DietCheckInController {

    private final DietCheckInService checkInService;
    private final UserService userService;

    @PostMapping
    public ApiResponse<DietCheckIn> add(@AuthenticationPrincipal UserDetails userDetails,
                                        @RequestBody Map<String, Object> body) {
        User user = userService.getByUsername(userDetails.getUsername());
        String dateStr = (String) body.get("date");
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now();
        String mealType = (String) body.get("mealType");
        Integer foodId = body.get("foodId") != null ? ((Number) body.get("foodId")).intValue() : null;
        Float quantity = body.get("quantity") != null ? ((Number) body.get("quantity")).floatValue() : 100f;
        if (foodId != null) {
            return ApiResponse.success(checkInService.addCheckIn(user.getId(), date, mealType, foodId, quantity));
        }
        String name = (String) body.get("name");
        Float calorie = body.get("calorie") != null ? ((Number) body.get("calorie")).floatValue() : 0f;
        Float protein = body.get("protein") != null ? ((Number) body.get("protein")).floatValue() : 0f;
        Float fat = body.get("fat") != null ? ((Number) body.get("fat")).floatValue() : 0f;
        Float carb = body.get("carbohydrate") != null ? ((Number) body.get("carbohydrate")).floatValue() : 0f;
        return ApiResponse.success(checkInService.addCustomCheckIn(user.getId(), date, mealType, name, calorie, protein, fat, carb));
    }

    @GetMapping("/date/{date}")
    public ApiResponse<List<DietCheckIn>> getByDate(@AuthenticationPrincipal UserDetails userDetails,
                                                    @PathVariable String date) {
        User user = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(checkInService.getByDate(user.getId(), LocalDate.parse(date)));
    }

    @GetMapping("/range")
    public ApiResponse<List<DietCheckIn>> getRange(@AuthenticationPrincipal UserDetails userDetails,
                                                   @RequestParam String start,
                                                   @RequestParam String end) {
        User user = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(checkInService.getBetween(user.getId(), LocalDate.parse(start), LocalDate.parse(end)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal UserDetails userDetails,
                                    @PathVariable Integer id) {
        User user = userService.getByUsername(userDetails.getUsername());
        checkInService.deleteCheckIn(id, user.getId());
        return ApiResponse.success(null);
    }
}
