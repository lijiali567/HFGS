package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 每日摄入记录，用于营养分析统计
 */
@Entity
@Table(name = "daily_intake")
@Data
public class DailyIntake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "total_calorie")
    private Float totalCalorie;

    @Column(name = "total_protein")
    private Float totalProtein;

    @Column(name = "total_fat")
    private Float totalFat;

    @Column(name = "total_carbohydrate")
    private Float totalCarbohydrate;
}
