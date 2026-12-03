
package com.careerdna.backend.dto;

import java.util.List;

public class SkillGapResponse {

    private String careerTitle;
    private List<String> matchedSkills;
    private List<SkillGapItem> missingSkills;

    public SkillGapResponse(
            String careerTitle,
            List<String> matchedSkills,
            List<SkillGapItem> missingSkills) {

        this.careerTitle = careerTitle;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
    }

    public String getCareerTitle() {
        return careerTitle;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<SkillGapItem> getMissingSkills() {
        return missingSkills;
    }

    public static class SkillGapItem {

        private String skill;
        private String priority;
        private String reason;

        public SkillGapItem(String skill, String priority, String reason) {
            this.skill = skill;
            this.priority = priority;
            this.reason = reason;
        }

        public String getSkill() {
            return skill;
        }

        public String getPriority() {
            return priority;
        }

        public String getReason() {
            return reason;
        }
    }
}
