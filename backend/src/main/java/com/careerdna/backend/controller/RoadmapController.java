
package com.careerdna.backend.controller;

import com.careerdna.backend.dto.RoadmapResponse;
import com.careerdna.backend.service.RoadmapService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roadmap")
@CrossOrigin(origins = "http://localhost:5173")
public class RoadmapController {

    private final RoadmapService service;

    public RoadmapController(RoadmapService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<RoadmapResponse> getRoadmap(
            @PathVariable Long studentId,
            @RequestParam String career) {

        return service.generateRoadmap(studentId, career)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
