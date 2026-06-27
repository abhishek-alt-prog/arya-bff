package com.arya.bff.service;

import com.arya.bff.dto.*;
import com.arya.bff.model.*;
import com.arya.bff.model.enums.*;
import com.arya.bff.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ChildRepository childRepository;
    private final LessonRepository lessonRepository;
    private final AssessmentResultRepository assessmentResultRepository;
    private final ProgressRepository progressRepository;
    private final RewardRepository rewardRepository;
    private final RewardService rewardService;

    // XP thresholds for each level
    private static final Map<Integer, Integer> LEVEL_THRESHOLDS = Map.of(
            1, 0, 2, 100, 3, 300, 4, 600, 5, 1000,
            6, 1500, 7, 2200, 8, 3000, 9, 4000, 10, 5000
    );

    private static final Map<Integer, String> LEVEL_TITLES = Map.of(
            1, "Curious Beginner", 2, "Eager Learner", 3, "Rising Star",
            4, "Knowledge Seeker", 5, "Smart Cookie", 6, "Brain Builder",
            7, "Super Scholar", 8, "Genius in Training", 9, "Master Mind",
            10, "Ultimate Champion"
    );

    /**
     * Build the full dashboard data for the home screen.
     */
    public DashboardDTO buildDashboard(String childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Child not found: " + childId));

        // Update streak
        updateStreak(child);

        List<Lesson> allLessons = lessonRepository.findByChildId(childId);
        List<Reward> recentRewards = rewardRepository.findByChildId(childId).stream()
                .sorted(Comparator.comparing(Reward::getEarnedAt).reversed())
                .limit(5)
                .toList();

        // Build subject summaries
        List<DashboardDTO.SubjectSummary> subjects = Arrays.stream(Subject.values())
                .map(subject -> buildSubjectSummary(childId, subject, allLessons))
                .collect(Collectors.toList());

        // Find next lesson (first NOT_STARTED lesson in sequence)
        LessonSummaryDTO nextLesson = allLessons.stream()
                .filter(l -> l.getStatus() == LessonStatus.NOT_STARTED)
                .min(Comparator.comparingInt(Lesson::getSequenceOrder))
                .map(this::toLessonSummary)
                .orElse(null);

        return DashboardDTO.builder()
                .childId(child.getId())
                .childName(child.getName())
                .avatarId(child.getAvatarId())
                .level(child.getLevel())
                .levelTitle(child.getLevelTitle())
                .totalXp(child.getTotalXp())
                .xpToNextLevel(getXpToNextLevel(child.getLevel(), child.getTotalXp()))
                .currentStreak(child.getCurrentStreak())
                .longestStreak(child.getLongestStreak())
                .subjects(subjects)
                .recentRewards(recentRewards.stream().map(this::toRewardDTO).collect(Collectors.toList()))
                .nextLesson(nextLesson)
                .build();
    }

    /**
     * Calculate star rating from assessment score (1-5 stars).
     */
    public int calculateStarRating(int score, int totalQuestions) {
        if (totalQuestions == 0) return 1;
        double pct = (double) score / totalQuestions * 100;
        if (pct >= 90) return 5;
        if (pct >= 75) return 4;
        if (pct >= 60) return 3;
        if (pct >= 40) return 2;
        return 1;
    }

    /**
     * Calculate XP earned from star rating.
     */
    public int calculateXp(int starRating) {
        return switch (starRating) {
            case 5 -> 50;
            case 4 -> 40;
            case 3 -> 30;
            case 2 -> 20;
            default -> 10;
        };
    }

    /**
     * Add XP and handle level-ups. Returns the new level if leveled up, null otherwise.
     */
    public Integer addXpAndCheckLevelUp(Child child, int xpToAdd) {
        int oldLevel = child.getLevel();
        child.setTotalXp(child.getTotalXp() + xpToAdd);

        // Determine new level
        int newLevel = 1;
        for (int lvl = 10; lvl >= 1; lvl--) {
            if (child.getTotalXp() >= LEVEL_THRESHOLDS.get(lvl)) {
                newLevel = lvl;
                break;
            }
        }

        if (newLevel > oldLevel) {
            child.setLevel(newLevel);
            child.setLevelTitle(LEVEL_TITLES.get(newLevel));
            childRepository.save(child);
            return newLevel;
        }

        childRepository.save(child);
        return null;
    }

    /**
     * Update the child's daily streak.
     */
    public void updateStreak(Child child) {
        LocalDate today = LocalDate.now();
        LocalDate lastActive = child.getLastActiveDate();

        if (lastActive == null || lastActive.isBefore(today.minusDays(1))) {
            // Streak broken or first login
            child.setCurrentStreak(1);
        } else if (lastActive.equals(today.minusDays(1))) {
            // Consecutive day
            child.setCurrentStreak(child.getCurrentStreak() + 1);
        }
        // Same day — no change

        if (child.getCurrentStreak() > child.getLongestStreak()) {
            child.setLongestStreak(child.getCurrentStreak());
        }

        child.setLastActiveDate(today);
        child.setUpdatedAt(LocalDateTime.now());
        childRepository.save(child);
    }

    /**
     * Update progress after an assessment.
     */
    public void updateProgress(String childId, Subject subject, String unitName,
                                String topicName, int starRating) {
        Progress progress = progressRepository
                .findByChildIdAndSubjectAndTopicName(childId, subject, topicName)
                .orElse(Progress.builder()
                        .childId(childId)
                        .subject(subject)
                        .unitName(unitName)
                        .topicName(topicName)
                        .lessonsTotal(1)
                        .currentDifficulty(Difficulty.EASY)
                        .build());

        progress.setLessonsCompleted(progress.getLessonsCompleted() + 1);
        // Update mastery as running average
        if (progress.getMasteryScore() == 0) {
            progress.setMasteryScore(starRating);
        } else {
            progress.setMasteryScore((progress.getMasteryScore() + starRating) / 2.0);
        }
        progress.setLastAssessedAt(LocalDateTime.now());

        progressRepository.save(progress);
    }

    private int getXpToNextLevel(int currentLevel, int totalXp) {
        if (currentLevel >= 10) return 0;
        return LEVEL_THRESHOLDS.get(currentLevel + 1) - totalXp;
    }

    private DashboardDTO.SubjectSummary buildSubjectSummary(String childId, Subject subject,
                                                             List<Lesson> allLessons) {
        List<Lesson> subjectLessons = allLessons.stream()
                .filter(l -> l.getSubject() == subject)
                .toList();

        long completed = subjectLessons.stream()
                .filter(l -> l.getStatus() == LessonStatus.COMPLETED)
                .count();

        double avgStars = subjectLessons.stream()
                .filter(l -> l.getStarRating() != null)
                .mapToInt(Lesson::getStarRating)
                .average()
                .orElse(0.0);

        int total = subjectLessons.size();
        double progressPct = total > 0 ? (double) completed / total * 100 : 0;

        String displayName = switch (subject) {
            case SCIENCE -> "Science";
            case MATHS -> "Maths";
            case ENGLISH -> "English";
        };

        String iconName = switch (subject) {
            case SCIENCE -> "flask";
            case MATHS -> "calculator";
            case ENGLISH -> "book-open";
        };

        return DashboardDTO.SubjectSummary.builder()
                .subject(subject)
                .displayName(displayName)
                .iconName(iconName)
                .lessonsCompleted((int) completed)
                .lessonsTotal(total)
                .progressPercent(Math.round(progressPct * 10) / 10.0)
                .avgStarRating(Math.round(avgStars * 10) / 10.0)
                .build();
    }

    private LessonSummaryDTO toLessonSummary(Lesson lesson) {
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

    private RewardDTO toRewardDTO(Reward reward) {
        return RewardDTO.builder()
                .id(reward.getId())
                .type(reward.getType())
                .name(reward.getName())
                .description(reward.getDescription())
                .iconName(reward.getIconName())
                .earnedAt(reward.getEarnedAt())
                .build();
    }
}
