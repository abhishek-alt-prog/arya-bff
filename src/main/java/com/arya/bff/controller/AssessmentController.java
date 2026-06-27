package com.arya.bff.controller;

import com.arya.bff.dto.AssessmentResultDTO;
import com.arya.bff.dto.AssessmentSubmitDTO;
import com.arya.bff.service.AssessmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping
    public ResponseEntity<AssessmentResultDTO> submitAssessment(
            @Valid @RequestBody AssessmentSubmitDTO submission) {
        return ResponseEntity.ok(assessmentService.submitAssessment(submission));
    }
}
