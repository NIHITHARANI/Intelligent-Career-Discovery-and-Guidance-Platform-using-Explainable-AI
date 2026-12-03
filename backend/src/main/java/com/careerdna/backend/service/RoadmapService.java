
package com.careerdna.backend.service;

import com.careerdna.backend.dto.RoadmapResponse;
import com.careerdna.backend.dto.SkillGapResponse;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class RoadmapService {

    private final SkillGapService skillGapService;

    public RoadmapService(SkillGapService skillGapService) {
        this.skillGapService = skillGapService;
    }

    public Optional<RoadmapResponse> generateRoadmap(
            Long studentId, String careerTitle) {

        Optional<SkillGapResponse> result =
                skillGapService.analyze(studentId, careerTitle);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        SkillGapResponse analysis = result.get();

        List<SkillGapResponse.SkillGapItem> missing =
                new ArrayList<>(analysis.getMissingSkills());

        // Learn foundational/high-priority skills first.
        missing.sort(Comparator.comparingInt(item -> {
            switch (item.getPriority()) {
                case "HIGH":
                    return 1;
                case "MEDIUM":
                    return 2;
                default:
                    return 3;
            }
        }));

        List<RoadmapResponse.RoadmapStep> steps = new ArrayList<>();

        int number = 1;

        for (SkillGapResponse.SkillGapItem item : missing) {

            String skill = item.getSkill();

            steps.add(new RoadmapResponse.RoadmapStep(
                    number++,
                    skill,
                    item.getPriority(),
                    getLearningActivity(skill),
                    getPracticalTask(skill),
                    getDuration(item.getPriority())
            ));
        }

        return Optional.of(new RoadmapResponse(
                analysis.getCareerTitle(),
                steps.size(),
                steps
        ));
    }

    private String getLearningActivity(String skill) {

        switch (skill.toLowerCase()) {

            case "statistics":
                return "Study probability, distributions, hypothesis testing and statistical concepts.";

            case "tensorflow":
                return "Learn TensorFlow basics, tensors, layers and model training.";

            case "deep learning":
                return "Study neural networks, activation functions, backpropagation and optimization.";

            case "machine learning":
                return "Learn supervised learning, unsupervised learning and model evaluation.";

            case "python":
                return "Practice Python fundamentals, data structures and libraries.";

            case "sql":
                return "Learn SQL queries, joins, grouping and database operations.";

            case "java":
                return "Practice Java fundamentals, OOP and problem solving.";

            case "docker":
                return "Learn containers, images and Dockerfile creation.";

            case "aws":
                return "Explore cloud fundamentals and core AWS services.";

            default:
                return "Study the fundamentals of " + skill + " and practice with guided examples.";
        }
    }

    private String getPracticalTask(String skill) {

        switch (skill.toLowerCase()) {

            case "statistics":
                return "Analyze a dataset and calculate mean, variance and correlations.";

            case "tensorflow":
                return "Build and train a simple neural network.";

            case "deep learning":
                return "Create a basic image or classification model.";

            case "machine learning":
                return "Build a prediction model and evaluate its performance.";

            case "python":
                return "Create a small Python application using functions and data structures.";

            case "sql":
                return "Design a database and write queries using joins and aggregations.";

            case "java":
                return "Build a small object-oriented Java application.";

            case "docker":
                return "Containerize a simple application.";

            case "aws":
                return "Deploy a small application using an AWS service.";

            default:
                return "Complete a mini project demonstrating " + skill + ".";
        }
    }

    private String getDuration(String priority) {

        switch (priority) {
            case "HIGH":
                return "2 weeks";
            case "MEDIUM":
                return "1 week";
            default:
                return "3-5 days";
        }
    }
}
