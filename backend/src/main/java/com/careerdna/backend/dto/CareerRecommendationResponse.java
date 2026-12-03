
package com.careerdna.backend.dto;

import java.util.List;

public class CareerRecommendationResponse {

    private String careerTitle;
    private int matchPercentage;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> reasons;

    public CareerRecommendationResponse(
            String careerTitle,
            int matchPercentage,
            List<String> matchedSkills,
            List<String> missingSkills,
            List<String> reasons) {

        this.careerTitle = careerTitle;
        this.matchPercentage = matchPercentage;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.reasons = reasons;
    }

    public String getCareerTitle() {
        return careerTitle;
    }

    public int getMatchPercentage() {
        return matchPercentage;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public List<String> getReasons() {
        return reasons;
    }
}
