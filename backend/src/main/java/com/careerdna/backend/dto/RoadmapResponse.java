
package com.careerdna.backend.dto;

import java.util.List;

public class RoadmapResponse {

    private String careerTitle;
    private int totalSteps;
    private List<RoadmapStep> steps;

    public RoadmapResponse(
            String careerTitle,
            int totalSteps,
            List<RoadmapStep> steps) {
        this.careerTitle = careerTitle;
        this.totalSteps = totalSteps;
        this.steps = steps;
    }

    public String getCareerTitle() {
        return careerTitle;
    }

    public int getTotalSteps() {
        return totalSteps;
    }

    public List<RoadmapStep> getSteps() {
        return steps;
    }

    public static class RoadmapStep {

        private int stepNumber;
        private String skill;
        private String priority;
        private String learningActivity;
        private String practicalTask;
        private String estimatedDuration;

        public RoadmapStep(
                int stepNumber,
                String skill,
                String priority,
                String learningActivity,
                String practicalTask,
                String estimatedDuration) {

            this.stepNumber = stepNumber;
            this.skill = skill;
            this.priority = priority;
            this.learningActivity = learningActivity;
            this.practicalTask = practicalTask;
            this.estimatedDuration = estimatedDuration;
        }

        public int getStepNumber() {
            return stepNumber;
        }

        public String getSkill() {
            return skill;
        }

        public String getPriority() {
            return priority;
        }

        public String getLearningActivity() {
            return learningActivity;
        }

        public String getPracticalTask() {
            return practicalTask;
        }

        public String getEstimatedDuration() {
            return estimatedDuration;
        }
    }
}
