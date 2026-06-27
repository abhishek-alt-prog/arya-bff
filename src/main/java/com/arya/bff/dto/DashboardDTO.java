package com.arya.bff.dto;

import com.arya.bff.model.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Dashboard data returned to the mobile app's home screen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    private String childId;
    private String childName;
    private String avatarId;
    private int level;
    private String levelTitle;
    private int totalXp;
    private int xpToNextLevel;
    private int currentStreak;
    private int longestStreak;
    private List<SubjectSummary> subjects;
    private List<RewardDTO> recentRewards;
    private LessonSummaryDTO nextLesson;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubjectSummary {
        private Subject subject;
        private String displayName;
        private String iconName;
        private int lessonsCompleted;
        private int lessonsTotal;
        private double progressPercent;
        private double avgStarRating;
    }
}
