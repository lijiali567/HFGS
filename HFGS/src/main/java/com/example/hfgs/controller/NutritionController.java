package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.DailyIntake;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.DailyIntakeService;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final DailyIntakeService dailyIntakeService;
    private final UserService userService;

    @GetMapping("/trend")
    public ApiResponse<List<DailyIntake>> getTrend(@AuthenticationPrincipal UserDetails userDetails,
                                                   @RequestParam(defaultValue = "7") int days) {
        User user = userService.getByUsername(userDetails.getUsername());
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days);
        return ApiResponse.success(dailyIntakeService.getIntakeBetween(user.getId(), start, end));
    }

    @GetMapping("/date/{date}")
    public ApiResponse<DailyIntake> getByDate(@AuthenticationPrincipal UserDetails userDetails,
                                               @PathVariable String date) {
        User user = userService.getByUsername(userDetails.getUsername());
        return dailyIntakeService.getByUserAndDate(user.getId(), LocalDate.parse(date))
            .map(ApiResponse::success)
            .orElse(ApiResponse.error("暂无该日期的摄入数据"));
    }
}
