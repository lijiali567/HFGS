package com.example.hfgs.service;

import com.example.hfgs.dto.ChangePasswordRequest;
import com.example.hfgs.dto.UserUpdateRequest;
import com.example.hfgs.entity.User;
import com.example.hfgs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User getById(Integer id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public User updateAvatar(String username, String avatarUrl) {
        User user = getByUsername(username);
        user.setAvatar(avatarUrl);
        return userRepository.save(user);
    }

    public User updateInfo(String username, UserUpdateRequest request) {
        User user = getByUsername(username);
        if (request.getHeight() != null) user.setHeight(request.getHeight());
        if (request.getWeight() != null) user.setWeight(request.getWeight());
        if (request.getAge() != null) user.setAge(request.getAge());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getActivityLevel() != null) user.setActivityLevel(request.getActivityLevel());
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getAvatar() != null) user.setAvatar(request.getAvatar());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        return userRepository.save(user);
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        User user = getByUsername(username);
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public void setUserStatus(Integer userId, String status) {
        User user = getById(userId);
        user.setStatus(status);
        userRepository.save(user);
    }

    public User createUser(User user, String rawPassword) {
        user.setPassword(passwordEncoder.encode(rawPassword));
        if (user.getStatus() == null) {
            user.setStatus("ACTIVE");
        }
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        return userRepository.save(user);
    }

    public User updateUserBasic(Integer id, User updated) {
        User user = getById(id);
        if (updated.getUsername() != null) {
            user.setUsername(updated.getUsername());
        }
        if (updated.getEmail() != null) {
            user.setEmail(updated.getEmail());
        }
        if (updated.getPhone() != null) {
            user.setPhone(updated.getPhone());
        }
        if (updated.getStatus() != null) {
            user.setStatus(updated.getStatus());
        }
        if (updated.getRole() != null) {
            user.setRole(updated.getRole());
        }
        return userRepository.save(user);
    }

    public double calculateBmi(User user) {
        if (user.getHeight() == null || user.getWeight() == null || user.getHeight() <= 0) {
            return 0;
        }
        double heightM = user.getHeight() / 100.0;
        return Math.round(user.getWeight() / (heightM * heightM) * 100.0) / 100.0;
    }

    /** Mifflin-St Jeor 公式计算 BMR */
    public double calculateBmr(User user) {
        if (user.getHeight() == null || user.getWeight() == null || user.getAge() == null) return 0;
        if ("男".equals(user.getGender()) || "male".equalsIgnoreCase(user.getGender())) {
            return Math.round((10 * user.getWeight() + 6.25 * user.getHeight() - 5 * user.getAge() + 5) * 100) / 100.0;
        }
        return Math.round((10 * user.getWeight() + 6.25 * user.getHeight() - 5 * user.getAge() - 161) * 100) / 100.0;
    }

    /** 根据活动水平计算每日热量需求 */
    public double calculateDailyCalorieNeed(User user) {
        double bmr = calculateBmr(user);
        if (bmr <= 0) return 0;
        double factor = switch (user.getActivityLevel() != null ? user.getActivityLevel() : "") {
            case "极高" -> 1.9;
            case "高度" -> 1.725;
            case "中度" -> 1.55;
            case "轻度" -> 1.375;
            case "久坐" -> 1.2;
            default -> 1.2;
        };
        return Math.round(bmr * factor * 100) / 100.0;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }
}
