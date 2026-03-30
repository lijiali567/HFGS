package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.dto.ChangePasswordRequest;
import com.example.hfgs.dto.UserUpdateRequest;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private static final Set<String> ALLOWED_AVATAR_EXT = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final UserService userService;

    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> getInfo(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getByUsername(userDetails.getUsername());
        double bmi = userService.calculateBmi(user);
        double bmr = userService.calculateBmr(user);
        double dailyCalorie = userService.calculateDailyCalorieNeed(user);
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("avatar", user.getAvatar());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("height", user.getHeight());
        map.put("weight", user.getWeight());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        map.put("activityLevel", user.getActivityLevel());
        map.put("role", user.getRole());
        map.put("status", user.getStatus());
        map.put("bmi", bmi);
        map.put("bmr", bmr);
        map.put("dailyCalorieNeed", dailyCalorie);
        return ApiResponse.success(map);
    }

    @PutMapping("/info")
    public ApiResponse<Map<String, Object>> updateInfo(@AuthenticationPrincipal UserDetails userDetails,
                                                       @RequestBody UserUpdateRequest request) {
        User user = userService.updateInfo(userDetails.getUsername(), request);
        double bmi = userService.calculateBmi(user);
        double bmr = userService.calculateBmr(user);
        double dailyCalorie = userService.calculateDailyCalorieNeed(user);
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("avatar", user.getAvatar());
        map.put("email", user.getEmail());
        map.put("phone", user.getPhone());
        map.put("height", user.getHeight());
        map.put("weight", user.getWeight());
        map.put("age", user.getAge());
        map.put("gender", user.getGender());
        map.put("activityLevel", user.getActivityLevel());
        map.put("bmi", bmi);
        map.put("bmr", bmr);
        map.put("dailyCalorieNeed", dailyCalorie);
        return ApiResponse.success(map);
    }

    @PostMapping("/avatar")
    public ApiResponse<Map<String, Object>> uploadAvatar(@AuthenticationPrincipal UserDetails userDetails,
                                                         @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择图片文件");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("仅支持图片格式");
        }
        try {
            Path uploadDir = Paths.get("uploads", "avatars").toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            }
            if (ext.isEmpty()) {
                ext = switch (contentType) {
                    case "image/jpeg" -> ".jpg";
                    case "image/png" -> ".png";
                    case "image/gif" -> ".gif";
                    case "image/webp" -> ".webp";
                    default -> "";
                };
            }
            if (ext.isEmpty() || !ALLOWED_AVATAR_EXT.contains(ext)) {
                throw new RuntimeException("仅支持 JPG、PNG、GIF、WebP 图片");
            }

            String filename = UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename);
            file.transferTo(target);

            String avatarUrl = "/uploads/avatars/" + filename;
            User user = userService.updateAvatar(userDetails.getUsername(), avatarUrl);
            double bmi = userService.calculateBmi(user);
            double bmr = userService.calculateBmr(user);
            double dailyCalorie = userService.calculateDailyCalorieNeed(user);
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("nickname", user.getNickname());
            map.put("avatar", user.getAvatar());
            map.put("email", user.getEmail());
            map.put("phone", user.getPhone());
            map.put("height", user.getHeight());
            map.put("weight", user.getWeight());
            map.put("age", user.getAge());
            map.put("gender", user.getGender());
            map.put("activityLevel", user.getActivityLevel());
            map.put("bmi", bmi);
            map.put("bmr", bmr);
            map.put("dailyCalorieNeed", dailyCalorie);
            return ApiResponse.success(map);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("头像上传失败: " + e.getMessage(), e);
        }
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                           @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userDetails.getUsername(), request);
        return ApiResponse.success(null);
    }
}
