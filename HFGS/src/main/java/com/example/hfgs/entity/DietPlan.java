package com.example.hfgs.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "diet_plan")
@Data
public class DietPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "total_calorie")
    private Float totalCalorie;

    @Column(name = "plan_type", length = 20)
    private String planType; // 减脂、增肌、维持

    @OneToMany(mappedBy = "dietPlan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DietPlanItem> items = new ArrayList<>();
}
