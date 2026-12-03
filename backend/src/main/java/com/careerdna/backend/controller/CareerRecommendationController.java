
package com.careerdna.backend.controller;

import com.careerdna.backend.dto.CareerRecommendationResponse;
import com.careerdna.backend.service.CareerRecommendationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "http://localhost:5173")
public class CareerRecommendationController {

    private final CareerRecommendationService service;

    public CareerRecommendationController(
            CareerRecommendationService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<List<CareerRecommendationResponse>>
            getRecommendations(@PathVariable Long studentId) {

        return service.recommend(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
