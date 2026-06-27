package com.arya.bff.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Returned after assessment submission — includes the score, star rating,
 * XP earned, and any new rewards unlocked.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentResultDTO {
    private String assessmentId;
    private int score;
    private int totalQuestions;
    private int starRating;
    private int xpEarned;
    private int newTotalXp;
    private Integer newLevel; // null if no level up
    private String newLevelTitle; // null if no level up
    private List<RewardDTO> newRewards; // newly earned rewards
    private int currentStreak;
}
