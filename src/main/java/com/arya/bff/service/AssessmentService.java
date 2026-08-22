package com.arya.bff.service;

import com.arya.bff.dto.*;
import com.arya.bff.model.*;
import com.arya.bff.model.enums.LessonStatus;
import com.arya.bff.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final LessonRepository lessonRepository;
    private final AssessmentResultRepository assessmentResultRepository;
    private final ChildRepository childRepository;
    private final ProgressService progressService;
    private final RewardService rewardService;

    /**
     * Grade and process an assessment submission.
     * - Scores the answers
     * - Calculates star rating and XP
     * - Updates lesson status
     * - Updates progress
     * - Awards XP and checks for level-up
     * - Checks for new rewards
     */
    public AssessmentResultDTO submitAssessment(AssessmentSubmitDTO submission) {
        Lesson lesson = lessonRepository.findById(submission.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + submission.getLessonId()));

        Child child = childRepository.findById(submission.getChildId())
                .orElseThrow(() -> new RuntimeException("Child not found: " + submission.getChildId()));

        // Grade answers
        List<AssessmentResult.AnswerRecord> graded = gradeAnswers(lesson, submission.getAnswers());
        int score = (int) graded.stream().filter(AssessmentResult.AnswerRecord::isCorrect).count();
        int total = graded.size();
        int starRating = progressService.calculateStarRating(score, total);
        int xpEarned = progressService.calculateXp(starRating);

        // Save assessment result
        AssessmentResult result = AssessmentResult.builder()
                .lessonId(lesson.getId())
                .childId(child.getId())
                .subject(lesson.getSubject())
                .unitName(lesson.getUnitName())
                .topicName(lesson.getTopicName())
                .answers(graded)
                .score(score)
                .totalQuestions(total)
                .starRating(starRating)
                .xpEarned(xpEarned)
                .submittedAt(LocalDateTime.now())
                .build();
        assessmentResultRepository.save(result);

        // Update lesson
        lesson.setStatus(LessonStatus.COMPLETED);
        lesson.setStarRating(starRating);
        lesson.setXpEarned(xpEarned);
        lesson.setCompletedAt(LocalDateTime.now());
        lessonRepository.save(lesson);

        // Update progress
        progressService.updateProgress(child.getId(), lesson.getSubject(),
                lesson.getUnitName(), lesson.getTopicName(), starRating);

        // Add XP and check level-up
        Integer newLevel = progressService.addXpAndCheckLevelUp(child, xpEarned);

        // Check rewards
        List<RewardDTO> newRewards = rewardService.checkAndAwardRewards(
                child.getId(), lesson, starRating);

        // Refresh child for latest data
        child = childRepository.findById(child.getId()).orElse(child);

        return AssessmentResultDTO.builder()
                .assessmentId(result.getId())
                .score(score)
                .totalQuestions(total)
                .starRating(starRating)
                .xpEarned(xpEarned)
                .newTotalXp(child.getTotalXp())
                .newLevel(newLevel)
                .newLevelTitle(newLevel != null ? child.getLevelTitle() : null)
                .newRewards(newRewards)
                .currentStreak(child.getCurrentStreak())
                .build();
    }

    public List<AssessmentResult> getResultsForChild(String childId) {
        return assessmentResultRepository.findByChildId(childId);
    }

    private List<AssessmentResult.AnswerRecord> gradeAnswers(Lesson lesson,
                                                              List<AssessmentSubmitDTO.AnswerDTO> answers) {
        return answers.stream().map(answer -> {
            Lesson.Question question = lesson.getAssessmentQuestions().stream()
                    .filter(q -> q.getId().equals(answer.getQuestionId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Question not found: " + answer.getQuestionId()));

            boolean correct = isCorrect(question, answer.getGivenAnswer());
            String correctAnswer = getCorrectAnswer(question);

            return AssessmentResult.AnswerRecord.builder()
                    .questionId(answer.getQuestionId())
                    .givenAnswer(answer.getGivenAnswer())
                    .correctAnswer(correctAnswer)
                    .correct(correct)
                    .timeSpentSeconds(answer.getTimeSpentSeconds())
                    .build();
        }).collect(Collectors.toList());
    }

    private boolean isCorrect(Lesson.Question question, String givenAnswer) {
        return switch (question.getType()) {
            case MCQ -> {
                try {
                    int idx = Integer.parseInt(givenAnswer);
                    yield idx == question.getCorrectOptionIndex();
                } catch (NumberFormatException e) {
                    // Also accept the option text directly
                    yield givenAnswer.equalsIgnoreCase(
                            question.getOptions().get(question.getCorrectOptionIndex()));
                }
            }
            case FILL_BLANK -> {
                String normalizedAnswer = givenAnswer.trim().toLowerCase();
                if (normalizedAnswer.equals(question.getCorrectAnswer().trim().toLowerCase())) {
                    yield true;
                }
                // Check acceptable alternatives
                yield question.getAcceptableAnswers() != null &&
                        question.getAcceptableAnswers().stream()
                                .anyMatch(a -> normalizedAnswer.equals(a.trim().toLowerCase()));
            }
            case DRAG_DROP -> {
                // For drag-drop, the answer is a JSON-encoded mapping
                yield givenAnswer.equals(question.getCorrectMapping().toString());
            }
        };
    }

    private String getCorrectAnswer(Lesson.Question question) {
        return switch (question.getType()) {
            case MCQ -> question.getOptions().get(question.getCorrectOptionIndex());
            case FILL_BLANK -> question.getCorrectAnswer();
            case DRAG_DROP -> question.getCorrectMapping().toString();
        };
    }
}
