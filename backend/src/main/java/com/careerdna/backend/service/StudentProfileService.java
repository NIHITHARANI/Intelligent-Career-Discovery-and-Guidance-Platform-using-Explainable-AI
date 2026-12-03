
package com.careerdna.backend.service;

import com.careerdna.backend.entity.StudentProfile;
import com.careerdna.backend.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentProfileService {

    private final StudentProfileRepository repository;

    public StudentProfileService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    public StudentProfile createProfile(StudentProfile profile) {
        return repository.save(profile);
    }

    public List<StudentProfile> getAllProfiles() {
        return repository.findAll();
    }

    public Optional<StudentProfile> getProfileById(Long id) {
        return repository.findById(id);
    }

    public Optional<StudentProfile> updateProfile(
            Long id, StudentProfile updatedProfile) {

        return repository.findById(id).map(existing -> {

            existing.setFullName(updatedProfile.getFullName());
            existing.setEmail(updatedProfile.getEmail());
            existing.setEducation(updatedProfile.getEducation());
            existing.setBranch(updatedProfile.getBranch());
            existing.setTechnicalSkills(updatedProfile.getTechnicalSkills());
            existing.setSkillProficiency(updatedProfile.getSkillProficiency());
            existing.setInterests(updatedProfile.getInterests());
            existing.setHobbies(updatedProfile.getHobbies());
            existing.setProjects(updatedProfile.getProjects());
            existing.setExperience(updatedProfile.getExperience());
            existing.setPreferredWorkEnvironment(
                    updatedProfile.getPreferredWorkEnvironment());
            existing.setLearningPreference(
                    updatedProfile.getLearningPreference());
            existing.setCareerGoal(updatedProfile.getCareerGoal());

            return repository.save(existing);
        });
    }

    public boolean deleteProfile(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
