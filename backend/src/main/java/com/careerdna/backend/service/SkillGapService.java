
package com.careerdna.backend.service;

import com.careerdna.backend.dto.CareerRecommendationResponse;
import com.careerdna.backend.dto.SkillGapResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class SkillGapService {

    private final CareerRecommendationService recommendationService;

    public SkillGapService(CareerRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    public Optional<SkillGapResponse> analyze(Long studentId, String careerTitle) {

        Optional<List<CareerRecommendationResponse>> recommendations =
                recommendationService.recommend(studentId);

        if (recommendations.isEmpty()) {
            return Optional.empty();
        }

        Optional<CareerRecommendationResponse> selectedCareer =
                recommendations.get().stream()
                        .filter(career -> career.getCareerTitle()
                                .equalsIgnoreCase(careerTitle.trim()))
                        .findFirst();

        if (selectedCareer.isEmpty()) {
            return Optional.empty();
        }

        CareerRecommendationResponse career = selectedCareer.get();

        List<SkillGapResponse.SkillGapItem> gaps = new ArrayList<>();

        for (String skill : career.getMissingSkills()) {

            String priority = getPriority(skill);
            String reason = getReason(skill);

            gaps.add(new SkillGapResponse.SkillGapItem(
                    skill, priority, reason
            ));
        }

        return Optional.of(new SkillGapResponse(
                career.getCareerTitle(),
                career.getMatchedSkills(),
                gaps
        ));
    }

    private String getPriority(String skill) {

        String value = skill.toLowerCase(Locale.ROOT);

        if (List.of(
                "python", "java", "sql", "statistics",
                "linux", "dsa", "oop"
        ).contains(value)) {
            return "HIGH";
        }

        if (List.of(
                "machine learning", "deep learning",
                "tensorflow", "docker", "aws"
        ).contains(value)) {
            return "MEDIUM";
        }

        return "LOW";
    }

    private String getReason(String skill) {

        String value = skill.toLowerCase(Locale.ROOT);

        if (List.of("python", "java", "sql", "linux", "dsa", "oop")
                .contains(value)) {
            return "A foundational technical skill used in this career.";
        }

        if (value.equals("statistics")) {
            return "Important for understanding data, models and evaluation.";
        }

        if (value.equals("machine learning")) {
            return "Important for building predictive models.";
        }

        if (value.equals("deep learning")) {
            return "Useful for developing neural-network-based solutions.";
        }

        if (value.equals("tensorflow")) {
            return "A framework used to build and train machine learning models.";
        }

        return "A relevant competency listed for this career path.";
    }
}
