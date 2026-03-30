package com.example.hfgs.controller;

import com.example.hfgs.dto.ApiResponse;
import com.example.hfgs.entity.BodyMetricRecord;
import com.example.hfgs.entity.ExerciseRecord;
import com.example.hfgs.entity.SleepRecord;
import com.example.hfgs.entity.User;
import com.example.hfgs.service.HealthRecordService;
import com.example.hfgs.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health-records")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;
    private final UserService userService;

    @GetMapping("/body-metrics")
    public ApiResponse<List<BodyMetricRecord>> listBodyOwn(@AuthenticationPrincipal UserDetails userDetails) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.listBodyOwn(u.getId()));
    }

    @GetMapping("/body-metrics/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<BodyMetricRecord>> listBodyAll() {
        return ApiResponse.success(healthRecordService.listBodyAll());
    }

    @PostMapping("/body-metrics")
    public ApiResponse<BodyMetricRecord> saveBody(@AuthenticationPrincipal UserDetails userDetails,
                                                  @RequestBody BodyMetricRecord r) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.saveBody(u.getId(), r));
    }

    @DeleteMapping("/body-metrics/{id}")
    public ApiResponse<Void> deleteBody(@AuthenticationPrincipal UserDetails userDetails,
                                        @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        healthRecordService.deleteBody(u.getId(), id);
        return ApiResponse.success(null);
    }

    @GetMapping("/exercise")
    public ApiResponse<List<ExerciseRecord>> listExerciseOwn(@AuthenticationPrincipal UserDetails userDetails) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.listExerciseOwn(u.getId()));
    }

    @GetMapping("/exercise/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ExerciseRecord>> listExerciseAll() {
        return ApiResponse.success(healthRecordService.listExerciseAll());
    }

    @PostMapping("/exercise")
    public ApiResponse<ExerciseRecord> saveExercise(@AuthenticationPrincipal UserDetails userDetails,
                                                    @RequestBody ExerciseRecord r) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.saveExercise(u.getId(), r));
    }

    @DeleteMapping("/exercise/{id}")
    public ApiResponse<Void> deleteExercise(@AuthenticationPrincipal UserDetails userDetails,
                                            @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        healthRecordService.deleteExercise(u.getId(), id);
        return ApiResponse.success(null);
    }

    @GetMapping("/sleep")
    public ApiResponse<List<SleepRecord>> listSleepOwn(@AuthenticationPrincipal UserDetails userDetails) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.listSleepOwn(u.getId()));
    }

    @GetMapping("/sleep/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<SleepRecord>> listSleepAll() {
        return ApiResponse.success(healthRecordService.listSleepAll());
    }

    @PostMapping("/sleep")
    public ApiResponse<SleepRecord> saveSleep(@AuthenticationPrincipal UserDetails userDetails,
                                              @RequestBody SleepRecord r) {
        User u = userService.getByUsername(userDetails.getUsername());
        return ApiResponse.success(healthRecordService.saveSleep(u.getId(), r));
    }

    @DeleteMapping("/sleep/{id}")
    public ApiResponse<Void> deleteSleep(@AuthenticationPrincipal UserDetails userDetails,
                                         @PathVariable Integer id) {
        User u = userService.getByUsername(userDetails.getUsername());
        healthRecordService.deleteSleep(u.getId(), id);
        return ApiResponse.success(null);
    }
}
