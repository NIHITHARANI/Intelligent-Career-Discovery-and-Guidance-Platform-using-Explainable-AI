
package com.careerdna.backend.service;

import com.careerdna.backend.dto.CareerRecommendationResponse;
import com.careerdna.backend.entity.StudentProfile;
import com.careerdna.backend.repository.StudentProfileRepository;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CareerRecommendationService {

    private final StudentProfileRepository repository;

    public CareerRecommendationService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    private static class CareerDefinition {

        String title;
        List<String> requiredSkills;
        List<String> interestKeywords;
        List<String> goalKeywords;
        String workEnvironment;
        String learningPreference;

        CareerDefinition(
                String title,
                List<String> requiredSkills,
                List<String> interestKeywords,
                List<String> goalKeywords,
                String workEnvironment,
                String learningPreference) {

            this.title = title;
            this.requiredSkills = requiredSkills;
            this.interestKeywords = interestKeywords;
            this.goalKeywords = goalKeywords;
            this.workEnvironment = workEnvironment;
            this.learningPreference = learningPreference;
        }
    }

    private final List<CareerDefinition> careers = List.of(

        new CareerDefinition(
            "Software Developer",
            List.of("Java", "Python", "DSA", "OOP", "SQL", "Git"),
            List.of("programming", "software", "problem solving", "development"),
            List.of("software developer", "software engineer", "developer"),
            "Collaborative",
            "Project Based Learning"
        ),

        new CareerDefinition(
            "Data Scientist",
            List.of("Python", "SQL", "Statistics", "Machine Learning", "Data Analysis"),
            List.of("data science", "statistics", "analytics", "research", "AI"),
            List.of("data scientist", "data science"),
            "Analytical",
            "Self Learning"
        ),

        new CareerDefinition(
            "Machine Learning Engineer",
            List.of("Python", "Machine Learning", "Statistics",
                    "TensorFlow", "Deep Learning", "SQL"),
            List.of("AI", "machine learning", "deep learning",
                    "automation", "research"),
            List.of("machine learning engineer", "AI engineer", "ML engineer"),
            "Collaborative",
            "Project Based Learning"
        ),

        new CareerDefinition(
            "Data Analyst",
            List.of("SQL", "Python", "Excel", "Statistics",
                    "Power BI", "Data Analysis"),
            List.of("data", "analytics", "statistics",
                    "business", "visualization"),
            List.of("data analyst", "business analyst", "analytics"),
            "Analytical",
            "Courses"
        ),

        new CareerDefinition(
            "DevOps Engineer",
            List.of("Linux", "Git", "Docker", "AWS",
                    "CI/CD", "Networking"),
            List.of("cloud", "automation", "infrastructure",
                    "deployment", "operations"),
            List.of("devops engineer", "cloud engineer", "devops"),
            "Collaborative",
            "Project Based Learning"
        ),

        new CareerDefinition(
            "UI/UX Designer",
            List.of("Figma", "User Research", "Wireframing",
                    "Prototyping", "UI Design"),
            List.of("design", "creativity", "user experience",
                    "visual design", "user research"),
            List.of("ui designer", "ux designer", "ui/ux designer"),
            "Creative",
            "Project Based Learning"
        )
    );

    public Optional<List<CareerRecommendationResponse>> recommend(Long studentId) {

        Optional<StudentProfile> optionalProfile =
                repository.findById(studentId);

        if (optionalProfile.isEmpty()) {
            return Optional.empty();
        }

        StudentProfile student = optionalProfile.get();

        Set<String> studentSkills =
                parseValues(student.getTechnicalSkills());

        String interests = normalize(student.getInterests());
        String careerGoal = normalize(student.getCareerGoal());
        String environment = normalize(student.getPreferredWorkEnvironment());
        String learning = normalize(student.getLearningPreference());

        List<CareerRecommendationResponse> results = new ArrayList<>();

        for (CareerDefinition career : careers) {

            List<String> matchedSkills = new ArrayList<>();
            List<String> missingSkills = new ArrayList<>();
            List<String> reasons = new ArrayList<>();

            for (String required : career.requiredSkills) {

                if (studentSkills.contains(normalize(required))) {
                    matchedSkills.add(required);
                } else {
                    missingSkills.add(required);
                }
            }

            double skillScore =
                    50.0 * matchedSkills.size() / career.requiredSkills.size();

            List<String> matchedInterests =
                    career.interestKeywords.stream()
                    .filter(keyword -> interests.contains(normalize(keyword)))
                    .collect(Collectors.toList());

            double interestScore =
                    30.0 * matchedInterests.size()
                    / career.interestKeywords.size();

            double goalScore = career.goalKeywords.stream()
                    .anyMatch(keyword -> careerGoal.contains(normalize(keyword)))
                    ? 10.0 : 0.0;

            double environmentScore =
                    environment.contains(normalize(career.workEnvironment))
                    ? 5.0 : 0.0;

            double learningScore =
                    learning.contains(normalize(career.learningPreference))
                    ? 5.0 : 0.0;

            int totalScore = (int) Math.round(
                    skillScore + interestScore + goalScore
                    + environmentScore + learningScore
            );

            if (!matchedSkills.isEmpty()) {
                reasons.add("Your existing skills match this career: "
                        + String.join(", ", matchedSkills));
            }

            if (!matchedInterests.isEmpty()) {
                reasons.add("Your interests align with: "
                        + String.join(", ", matchedInterests));
            }

            if (goalScore > 0) {
                reasons.add("This career aligns with your stated career goal.");
            }

            if (environmentScore > 0) {
                reasons.add("Your preferred work environment matches.");
            }

            if (learningScore > 0) {
                reasons.add("Your learning preference matches.");
            }

            if (reasons.isEmpty()) {
                reasons.add("This career is included as an option to explore.");
            }

            results.add(new CareerRecommendationResponse(
                    career.title,
                    totalScore,
                    matchedSkills,
                    missingSkills,
                    reasons
            ));
        }

        results.sort(
                Comparator.comparingInt(
                        CareerRecommendationResponse::getMatchPercentage
                ).reversed()
        );

        return Optional.of(results);
    }

    private Set<String> parseValues(String value) {

        if (value == null || value.isBlank()) {
            return new HashSet<>();
        }

        return Arrays.stream(value.split("[,;]"))
                .map(this::normalize)
                .map(skill -> skill.split(":")[0].trim())
                .collect(Collectors.toSet());
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.toLowerCase(Locale.ROOT).trim();
    }
}
