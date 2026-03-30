package com.example.hfgs.service;

import com.example.hfgs.entity.BodyMetricRecord;
import com.example.hfgs.entity.ExerciseRecord;
import com.example.hfgs.entity.SleepRecord;
import com.example.hfgs.entity.User;
import com.example.hfgs.repository.BodyMetricRecordRepository;
import com.example.hfgs.repository.ExerciseRecordRepository;
import com.example.hfgs.repository.SleepRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final BodyMetricRecordRepository bodyMetricRecordRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final SleepRecordRepository sleepRecordRepository;
    private final UserService userService;

    public List<BodyMetricRecord> listBodyOwn(Integer userId) {
        return bodyMetricRecordRepository.findByUserIdOrderByRecordDateDesc(userId);
    }

    public List<BodyMetricRecord> listBodyAll() {
        return bodyMetricRecordRepository.findAllByOrderByRecordDateDesc();
    }

    @Transactional
    public BodyMetricRecord saveBody(Integer userId, BodyMetricRecord r) {
        if (r.getRecordDate() == null) throw new RuntimeException("请选择日期");
        if (r.getId() != null) {
            BodyMetricRecord ex = bodyMetricRecordRepository.findById(r.getId()).orElseThrow(() -> new RuntimeException("记录不存在"));
            if (!ex.getUserId().equals(userId)) throw new RuntimeException("无权修改");
            ex.setRecordDate(r.getRecordDate());
            ex.setSystolic(r.getSystolic());
            ex.setDiastolic(r.getDiastolic());
            ex.setBloodSugar(r.getBloodSugar());
            ex.setHeartRate(r.getHeartRate());
            ex.setWeight(r.getWeight());
            ex.setNote(r.getNote());
            return bodyMetricRecordRepository.save(ex);
        }
        r.setUserId(userId);
        return bodyMetricRecordRepository.save(r);
    }

    @Transactional
    public void deleteBody(Integer requestUserId, Integer id) {
        BodyMetricRecord r = bodyMetricRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("记录不存在"));
        User u = userService.getById(requestUserId);
        if (!r.getUserId().equals(requestUserId) && !"ADMIN".equals(u.getRole())) {
            throw new RuntimeException("无权删除");
        }
        bodyMetricRecordRepository.deleteById(id);
    }

    public List<ExerciseRecord> listExerciseOwn(Integer userId) {
        return exerciseRecordRepository.findByUserIdOrderByRecordDateDesc(userId);
    }

    public List<ExerciseRecord> listExerciseAll() {
        return exerciseRecordRepository.findAllByOrderByRecordDateDesc();
    }

    @Transactional
    public ExerciseRecord saveExercise(Integer userId, ExerciseRecord r) {
        if (r.getRecordDate() == null) throw new RuntimeException("请选择日期");
        if (r.getId() != null) {
            ExerciseRecord ex = exerciseRecordRepository.findById(r.getId()).orElseThrow(() -> new RuntimeException("记录不存在"));
            if (!ex.getUserId().equals(userId)) throw new RuntimeException("无权修改");
            ex.setRecordDate(r.getRecordDate());
            ex.setActivityName(r.getActivityName());
            ex.setDurationMinutes(r.getDurationMinutes());
            ex.setCalories(r.getCalories());
            ex.setNote(r.getNote());
            return exerciseRecordRepository.save(ex);
        }
        r.setUserId(userId);
        return exerciseRecordRepository.save(r);
    }

    @Transactional
    public void deleteExercise(Integer requestUserId, Integer id) {
        ExerciseRecord r = exerciseRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("记录不存在"));
        User u = userService.getById(requestUserId);
        if (!r.getUserId().equals(requestUserId) && !"ADMIN".equals(u.getRole())) {
            throw new RuntimeException("无权删除");
        }
        exerciseRecordRepository.deleteById(id);
    }

    public List<SleepRecord> listSleepOwn(Integer userId) {
        return sleepRecordRepository.findByUserIdOrderByRecordDateDesc(userId);
    }

    public List<SleepRecord> listSleepAll() {
        return sleepRecordRepository.findAllByOrderByRecordDateDesc();
    }

    @Transactional
    public SleepRecord saveSleep(Integer userId, SleepRecord r) {
        if (r.getRecordDate() == null) throw new RuntimeException("请选择日期");
        if (r.getId() != null) {
            SleepRecord ex = sleepRecordRepository.findById(r.getId()).orElseThrow(() -> new RuntimeException("记录不存在"));
            if (!ex.getUserId().equals(userId)) throw new RuntimeException("无权修改");
            ex.setRecordDate(r.getRecordDate());
            ex.setSleepHours(r.getSleepHours());
            ex.setQuality(r.getQuality());
            ex.setNote(r.getNote());
            return sleepRecordRepository.save(ex);
        }
        r.setUserId(userId);
        return sleepRecordRepository.save(r);
    }

    @Transactional
    public void deleteSleep(Integer requestUserId, Integer id) {
        SleepRecord r = sleepRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("记录不存在"));
        User u = userService.getById(requestUserId);
        if (!r.getUserId().equals(requestUserId) && !"ADMIN".equals(u.getRole())) {
            throw new RuntimeException("无权删除");
        }
        sleepRecordRepository.deleteById(id);
    }
}
