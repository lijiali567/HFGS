package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.DailyMood;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.DailyMoodService;
import com.example.hfgs.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/daily-mood")
@RequiredArgsConstructor
public class DailyMoodController {

    private final DailyMoodService dailyMoodService;
    private final UserService userService;

    @GetMapping
    public ApiResponse<DailyMood> get(@AuthenticationPrincipal UserDetails userDetails,
                                      @RequestParam(required = false) String date) {
        User user = userService.getByUsername(userDetails.getUsername());
        LocalDate d = date != null && !date.isBlank() ? LocalDate.parse(date) : LocalDate.now();
        return ApiResponse.success(dailyMoodService.getOrNull(user.getId(), d));
    }

    @PutMapping
    public ApiResponse<DailyMood> save(@AuthenticationPrincipal UserDetails userDetails,
                                       @RequestBody MoodReq req) {
        User user = userService.getByUsername(userDetails.getUsername());
        LocalDate d = req.getDate() != null ? LocalDate.parse(req.getDate()) : LocalDate.now();
        return ApiResponse.success(dailyMoodService.save(user.getId(), d, req.getMood()));
    }

    @Data
    public static class MoodReq {
        private String date;
        private String mood;
    }
}
