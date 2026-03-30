package com.example.hfgs.repository;

import com.example.hfgs.entity.SleepRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SleepRecordRepository extends JpaRepository<SleepRecord, Integer> {

    List<SleepRecord> findByUserIdOrderByRecordDateDesc(Integer userId);

    List<SleepRecord> findAllByOrderByRecordDateDesc();
}
