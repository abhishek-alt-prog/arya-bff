package com.arya.bff.service;

import com.arya.bff.dto.LessonDTO;
import com.arya.bff.dto.LessonSummaryDTO;
import com.arya.bff.model.Course;
import com.arya.bff.model.Lesson;
import com.arya.bff.model.enums.LessonStatus;
import com.arya.bff.model.enums.Subject;
import com.arya.bff.repository.CourseRepository;
import com.arya.bff.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;

    /**
     * Get all lessons for a child in a subject, grouped by unit.
     */
    public List<LessonSummaryDTO> getLessonsForSubject(String childId, Subject subject) {
        return lessonRepository.findByChildIdAndSubjectOrderBySequenceOrder(childId, subject)
                .stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    /**
     * Get full lesson content by ID.
     */
    public LessonDTO getLesson(String lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));
        return toDTO(lesson);
    }

    /**
     * Mark a lesson as in-progress.
     */
    public void startLesson(String lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));

        if (lesson.getStatus() == LessonStatus.NOT_STARTED) {
            lesson.setStatus(LessonStatus.IN_PROGRESS);
            lesson.setStartedAt(LocalDateTime.now());
            lessonRepository.save(lesson);
            log.info("Lesson {} started", lessonId);
        }
    }

    /**
     * Get the next available lesson for a child (first NOT_STARTED in sequence).
     */
    public LessonSummaryDTO getNextLesson(String childId) {
        return lessonRepository.findByChildIdAndStatus(childId, LessonStatus.NOT_STARTED)
                .stream()
                .min(Comparator.comparingInt(Lesson::getSequenceOrder))
                .map(this::toSummary)
                .orElse(null);
    }

    /**
     * Save a batch of lessons (used by the agent).
     */
    public List<Lesson> saveLessons(List<Lesson> lessons) {
        return lessonRepository.saveAll(lessons);
    }

    private LessonDTO toDTO(Lesson lesson) {
        return LessonDTO.builder()
                .id(lesson.getId())
                .subject(lesson.getSubject())
                .unitName(lesson.getUnitName())
                .topicName(lesson.getTopicName())
                .sequenceOrder(lesson.getSequenceOrder())
                .difficulty(lesson.getDifficulty())
                .content(lesson.getContent())
                .assessmentQuestions(lesson.getAssessmentQuestions())
                .status(lesson.getStatus())
                .starRating(lesson.getStarRating())
                .build();
    }

    private LessonSummaryDTO toSummary(Lesson lesson) {
        return LessonSummaryDTO.builder()
                .id(lesson.getId())
                .subject(lesson.getSubject())
                .unitName(lesson.getUnitName())
                .topicName(lesson.getTopicName())
                .sequenceOrder(lesson.getSequenceOrder())
                .difficulty(lesson.getDifficulty())
                .status(lesson.getStatus())
                .starRating(lesson.getStarRating())
                .contentTitle(lesson.getContent() != null ? lesson.getContent().getTitle() : null)
                .build();
    }
}
