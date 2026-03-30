package com.example.hfgs.repository;

import com.example.hfgs.entity.BodyMetricRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BodyMetricRecordRepository extends JpaRepository<BodyMetricRecord, Integer> {

    List<BodyMetricRecord> findByUserIdOrderByRecordDateDesc(Integer userId);

    List<BodyMetricRecord> findAllByOrderByRecordDateDesc();
}
