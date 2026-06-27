package com.arya.bff.controller;

import com.arya.bff.model.AssessmentResult;
import com.arya.bff.model.Course;
import com.arya.bff.model.Lesson;
import com.arya.bff.model.Progress;
import com.arya.bff.model.enums.Subject;
import com.arya.bff.repository.CourseRepository;
import com.arya.bff.repository.ProgressRepository;
import com.arya.bff.service.AssessmentService;
import com.arya.bff.service.LessonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Endpoints used by the AI agent for course management.
 * These are separate from the mobile app endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final CourseRepository courseRepository;
    private final LessonService lessonService;
    private final AssessmentService assessmentService;
    private final ProgressRepository progressRepository;

    /**
     * Get all courses for a child.
     */
    @GetMapping("/children/{childId}/courses")
    public ResponseEntity<List<Course>> getCourses(@PathVariable String childId) {
        return ResponseEntity.ok(courseRepository.findByChildId(childId));
    }

    /**
     * Get course for a specific subject.
     */
    @GetMapping("/children/{childId}/courses/{subject}")
    public ResponseEntity<Course> getCourse(@PathVariable String childId,
                                             @PathVariable Subject subject) {
        return courseRepository.findByChildIdAndSubject(childId, subject)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create or update a course plan.
     */
    @PostMapping("/courses")
    public ResponseEntity<Course> upsertCourse(@RequestBody Course course) {
        course.setLastUpdatedAt(LocalDateTime.now());
        if (course.getGeneratedAt() == null) {
            course.setGeneratedAt(LocalDateTime.now());
        }
        log.info("Agent upserting course for child {} subject {}",
                course.getChildId(), course.getSubject());
        return ResponseEntity.ok(courseRepository.save(course));
    }

    /**
     * Create or update lessons in bulk.
     */
    @PostMapping("/lessons")
    public ResponseEntity<List<Lesson>> upsertLessons(@RequestBody List<Lesson> lessons) {
        log.info("Agent upserting {} lessons", lessons.size());
        return ResponseEntity.ok(lessonService.saveLessons(lessons));
    }

    /**
     * Get all assessment results for a child (used by agent for adaptation).
     */
    @GetMapping("/children/{childId}/assessment-results")
    public ResponseEntity<List<AssessmentResult>> getAssessmentResults(
            @PathVariable String childId) {
        return ResponseEntity.ok(assessmentService.getResultsForChild(childId));
    }

    /**
     * Get progress data for a child (used by agent for adaptation).
     */
    @GetMapping("/children/{childId}/progress")
    public ResponseEntity<List<Progress>> getProgress(@PathVariable String childId) {
        return ResponseEntity.ok(progressRepository.findByChildId(childId));
    }

    /**
     * Mark a course as completed.
     */
    @PutMapping("/courses/{courseId}/mark-done")
    public ResponseEntity<Course> markCourseDone(@PathVariable String courseId) {
        return courseRepository.findById(courseId)
                .map(course -> {
                    course.setStatus("COMPLETED");
                    course.setLastUpdatedAt(LocalDateTime.now());
                    return ResponseEntity.ok(courseRepository.save(course));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
