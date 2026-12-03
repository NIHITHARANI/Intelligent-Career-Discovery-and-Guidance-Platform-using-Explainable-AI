
package com.careerdna.backend.repository;

import com.careerdna.backend.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningProgressRepository
        extends JpaRepository<LearningProgress, Long> {

    List<LearningProgress> findByStudentIdAndCareerTitle(
            Long studentId,
            String careerTitle
    );

    Optional<LearningProgress> findByStudentIdAndCareerTitleAndSkill(
            Long studentId,
            String careerTitle,
            String skill
    );
}
