package com.example.hfgs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 体重记录
 */
@Entity
@Table(name = "weight_record")
@Data
public class WeightRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Float weight;
}
