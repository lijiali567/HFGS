package com.example.hfgs.service;

import com.example.hfgs.entity.DailyMood;
import com.example.hfgs.repository.DailyMoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DailyMoodService {

    private final DailyMoodRepository dailyMoodRepository;

    private static final java.util.Set<String> ALLOWED = java.util.Set.of("开心", "难过", "平静", "疲惫", "焦虑");

    public DailyMood getOrNull(Integer userId, LocalDate date) {
        return dailyMoodRepository.findByUserIdAndRecordDate(userId, date).orElse(null);
    }

    @Transactional
    public DailyMood save(Integer userId, LocalDate date, String mood) {
        if (mood == null || mood.isBlank()) {
            throw new RuntimeException("请选择心情");
        }
        if (!ALLOWED.contains(mood.trim())) {
            throw new RuntimeException("心情选项不合法");
        }
        DailyMood dm = dailyMoodRepository.findByUserIdAndRecordDate(userId, date).orElseGet(DailyMood::new);
        dm.setUserId(userId);
        dm.setRecordDate(date);
        dm.setMood(mood.trim());
        return dailyMoodRepository.save(dm);
    }
}
