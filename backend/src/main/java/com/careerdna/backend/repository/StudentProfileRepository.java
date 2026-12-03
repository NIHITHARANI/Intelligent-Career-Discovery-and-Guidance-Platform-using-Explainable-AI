
package com.careerdna.backend.repository;

import com.careerdna.backend.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentProfileRepository
        extends JpaRepository<StudentProfile, Long> {
}
