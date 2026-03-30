package com.example.hfgs.service;

import com.example.hfgs.entity.DailyIntake;
import com.example.hfgs.entity.DietCheckIn;
import com.example.hfgs.entity.DietPlan;
import com.example.hfgs.entity.DietPlanItem;
import com.example.hfgs.repository.DailyIntakeRepository;
import com.example.hfgs.repository.DietCheckInRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DailyIntakeService {

    private final DailyIntakeRepository dailyIntakeRepository;
    private final DietCheckInRepository dietCheckInRepository;

    public void updateFromPlan(DietPlan plan) {
        float totalCal = 0, totalPro = 0, totalFat = 0, totalCarb = 0;
        for (DietPlanItem item : plan.getItems()) {
            float ratio = item.getQuantity() / 100f;
            totalCal += item.getFood().getCalorie() * ratio;
            totalPro += item.getFood().getProtein() * ratio;
            totalFat += item.getFood().getFat() * ratio;
            totalCarb += item.getFood().getCarbohydrate() * ratio;
        }
        Optional<DailyIntake> opt = dailyIntakeRepository.findByUserIdAndDate(plan.getUserId(), plan.getDate());
        DailyIntake intake = opt.orElseGet(DailyIntake::new);
        if (opt.isEmpty()) {
            intake.setUserId(plan.getUserId());
            intake.setDate(plan.getDate());
        }
        intake.setTotalCalorie(totalCal);
        intake.setTotalProtein(totalPro);
        intake.setTotalFat(totalFat);
        intake.setTotalCarbohydrate(totalCarb);
        dailyIntakeRepository.save(intake);
    }

    public List<DailyIntake> getIntakeBetween(Integer userId, LocalDate start, LocalDate end) {
        return dailyIntakeRepository.findByUserIdAndDateBetweenOrderByDateAsc(userId, start, end);
    }

    public Optional<DailyIntake> getByUserAndDate(Integer userId, LocalDate date) {
        return dailyIntakeRepository.findByUserIdAndDate(userId, date);
    }

    public void recalculateFromCheckIn(Integer userId, LocalDate date) {
        List<DietCheckIn> list = dietCheckInRepository.findByUserIdAndDate(userId, date);
        float totalCal = 0, totalPro = 0, totalFat = 0, totalCarb = 0;
        for (DietCheckIn c : list) {
            totalCal += c.getCalorie() != null ? c.getCalorie() : 0;
            totalPro += c.getProtein() != null ? c.getProtein() : 0;
            totalFat += c.getFat() != null ? c.getFat() : 0;
            totalCarb += c.getCarbohydrate() != null ? c.getCarbohydrate() : 0;
        }
        Optional<DailyIntake> opt = dailyIntakeRepository.findByUserIdAndDate(userId, date);
        DailyIntake intake = opt.orElseGet(DailyIntake::new);
        if (opt.isEmpty()) {
            intake.setUserId(userId);
            intake.setDate(date);
        }
        intake.setTotalCalorie(totalCal);
        intake.setTotalProtein(totalPro);
        intake.setTotalFat(totalFat);
        intake.setTotalCarbohydrate(totalCarb);
        dailyIntakeRepository.save(intake);
    }
}
