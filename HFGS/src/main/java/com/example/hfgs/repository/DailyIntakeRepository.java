package com.example.hfgs.repository;

import com.example.hfgs.entity.DailyIntake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyIntakeRepository extends JpaRepository<DailyIntake, Integer> {

    Optional<DailyIntake> findByUserIdAndDate(Integer userId, LocalDate date);

    List<DailyIntake> findByUserIdAndDateBetweenOrderByDateAsc(Integer userId, LocalDate start, LocalDate end);
}
