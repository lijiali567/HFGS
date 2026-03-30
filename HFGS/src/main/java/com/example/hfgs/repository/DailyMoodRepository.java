package com.example.hfgs.repository;

import com.example.hfgs.entity.DailyMood;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyMoodRepository extends JpaRepository<DailyMood, Integer> {

    Optional<DailyMood> findByUserIdAndRecordDate(Integer userId, LocalDate recordDate);
}
