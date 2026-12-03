
package com.careerdna.backend.controller;

import com.careerdna.backend.dto.SkillGapResponse;
import com.careerdna.backend.service.SkillGapService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skill-gaps")
@CrossOrigin(origins = "http://localhost:5173")
public class SkillGapController {

    private final SkillGapService service;

    public SkillGapController(SkillGapService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<SkillGapResponse> analyzeSkillGaps(
            @PathVariable Long studentId,
            @RequestParam String career) {

        return service.analyze(studentId, career)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
