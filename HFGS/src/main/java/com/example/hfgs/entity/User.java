package com.example.hfgs.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 50)
    private String nickname;

    @Column(length = 255)
    private String avatar;

    @Column(length = 20)
    private String status = "ACTIVE"; // ACTIVE, DISABLED

    private Float height;

    private Float weight;

    private Integer age;

    @Column(length = 10)
    private String gender;

    @Column(name = "activity_level", length = 20)
    private String activityLevel; // 久坐、轻度、中度、高度、极高

    @Column(length = 20)
    private String role = "USER"; // USER, ADMIN

    @Transient
    private Double bmi; // 计算得出，不持久化
}
