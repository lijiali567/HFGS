package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "daily_mood", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "record_date"}))
@Data
public class DailyMood {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    /** 如：开心、难过、平静、疲惫、焦虑 */
    @Column(nullable = false, length = 20)
    private String mood;
}
