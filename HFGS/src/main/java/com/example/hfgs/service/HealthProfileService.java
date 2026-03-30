package com.example.hfgs.service;

import com.example.hfgs.dto.HealthProfileRequest;
import com.example.hfgs.entity.HealthProfile;
import com.example.hfgs.repository.HealthProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthProfileService {

    private final HealthProfileRepository healthProfileRepository;

    public HealthProfile getOrCreate(Integer userId) {
        return healthProfileRepository.findByUserId(userId)
            .orElseGet(() -> {
                HealthProfile p = new HealthProfile();
                p.setUserId(userId);
                return healthProfileRepository.save(p);
            });
    }

    public HealthProfile save(Integer userId, HealthProfileRequest req) {
        HealthProfile p = getOrCreate(userId);
        if (req.getHealthGoal() != null) p.setHealthGoal(req.getHealthGoal());
        if (req.getAllergyIngredients() != null) p.setAllergyIngredients(req.getAllergyIngredients());
        if (req.getChronicDiseases() != null) p.setChronicDiseases(req.getChronicDiseases());
        if (req.getTastePreference() != null) p.setTastePreference(req.getTastePreference());
        if (req.getIngredientPreference() != null) p.setIngredientPreference(req.getIngredientPreference());
        return healthProfileRepository.save(p);
    }
}
