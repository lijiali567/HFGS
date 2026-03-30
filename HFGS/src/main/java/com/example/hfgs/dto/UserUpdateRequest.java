package com.example.hfgs.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {

    private Float height;
    private Float weight;
    private Integer age;
    private String gender;
    private String activityLevel;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
}
