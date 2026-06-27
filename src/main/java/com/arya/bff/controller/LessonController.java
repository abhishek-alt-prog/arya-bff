package com.arya.bff.controller;

import com.arya.bff.dto.LessonDTO;
import com.arya.bff.dto.LessonSummaryDTO;
import com.arya.bff.model.enums.Subject;
import com.arya.bff.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/children/{childId}/lessons/{subject}")
    public ResponseEntity<List<LessonSummaryDTO>> getLessonsForSubject(
            @PathVariable String childId,
            @PathVariable Subject subject) {
        return ResponseEntity.ok(lessonService.getLessonsForSubject(childId, subject));
    }

    @GetMapping("/lessons/{lessonId}")
    public ResponseEntity<LessonDTO> getLesson(@PathVariable String lessonId) {
        return ResponseEntity.ok(lessonService.getLesson(lessonId));
    }

    @PostMapping("/lessons/{lessonId}/start")
    public ResponseEntity<Void> startLesson(@PathVariable String lessonId) {
        lessonService.startLesson(lessonId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/children/{childId}/next-lesson")
    public ResponseEntity<LessonSummaryDTO> getNextLesson(@PathVariable String childId) {
        LessonSummaryDTO next = lessonService.getNextLesson(childId);
        if (next == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(next);
    }
}
