package com.example.hfgs.repository;

import com.example.hfgs.entity.ExerciseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRecordRepository extends JpaRepository<ExerciseRecord, Integer> {

    List<ExerciseRecord> findByUserIdOrderByRecordDateDesc(Integer userId);

    List<ExerciseRecord> findAllByOrderByRecordDateDesc();
}
