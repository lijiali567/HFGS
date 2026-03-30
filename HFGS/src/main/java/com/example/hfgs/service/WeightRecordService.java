package com.example.hfgs.service;

import com.example.hfgs.entity.WeightRecord;
import com.example.hfgs.repository.WeightRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WeightRecordService {

    private final WeightRecordRepository weightRecordRepository;

    public WeightRecord addOrUpdate(Integer userId, LocalDate date, Float weight) {
        Optional<WeightRecord> opt = weightRecordRepository.findByUserIdAndDate(userId, date);
        WeightRecord r;
        if (opt.isPresent()) {
            r = opt.get();
            r.setWeight(weight);
        } else {
            r = new WeightRecord();
            r.setUserId(userId);
            r.setDate(date);
            r.setWeight(weight);
        }
        return weightRecordRepository.save(r);
    }

    public List<WeightRecord> getByUserId(Integer userId) {
        return weightRecordRepository.findByUserIdOrderByDateDesc(userId);
    }

    public List<WeightRecord> getBetween(Integer userId, LocalDate start, LocalDate end) {
        return weightRecordRepository.findByUserIdAndDateBetweenOrderByDateAsc(userId, start, end);
    }

    public void delete(Integer id, Integer userId) {
        WeightRecord r = weightRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("记录不存在"));
        if (!r.getUserId().equals(userId)) throw new RuntimeException("无权限");
        weightRecordRepository.delete(r);
    }
}
