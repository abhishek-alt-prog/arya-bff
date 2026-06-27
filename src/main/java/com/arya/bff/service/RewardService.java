package com.arya.bff.service;

import com.arya.bff.dto.RewardDTO;
import com.arya.bff.model.*;
import com.arya.bff.model.enums.*;
import com.arya.bff.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardService {

    private final RewardRepository rewardRepository;
    private final LessonRepository lessonRepository;
    private final ProgressRepository progressRepository;

    /**
     * Check and award any rewards earned after a lesson completion.
     * Returns newly earned rewards.
     */
    public List<RewardDTO> checkAndAwardRewards(String childId, Lesson completedLesson, int starRating) {
        List<Reward> newRewards = new ArrayList<>();
        List<Reward> existingRewards = rewardRepository.findByChildId(childId);

        // 1. First lesson in a subject → Subject Explorer badge
        checkFirstLessonBadge(childId, completedLesson.getSubject(), existingRewards, newRewards);

        // 2. All lessons in a topic completed → Topic badge
        checkTopicCompletionBadge(childId, completedLesson, existingRewards, newRewards);

        // 3. Unit completion medals (Bronze/Silver/Gold based on avg stars)
        checkUnitMedals(childId, completedLesson, existingRewards, newRewards);

        // 4. Subject milestone trophies (50% and 100%)
        checkSubjectTrophies(childId, completedLesson.getSubject(), existingRewards, newRewards);

        // Save all new rewards
        if (!newRewards.isEmpty()) {
            rewardRepository.saveAll(newRewards);
            log.info("Awarded {} new rewards to child {}", newRewards.size(), childId);
        }

        return newRewards.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<RewardDTO> getRewardsForChild(String childId) {
        return rewardRepository.findByChildId(childId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private void checkFirstLessonBadge(String childId, Subject subject,
                                        List<Reward> existing, List<Reward> newRewards) {
        String badgeName = subject.name() + "_EXPLORER";
        boolean alreadyHas = existing.stream()
                .anyMatch(r -> r.getType() == RewardType.BADGE && r.getName().equals(badgeName));

        if (!alreadyHas) {
            String displayName = switch (subject) {
                case SCIENCE -> "Science Explorer 🔬";
                case MATHS -> "Maths Explorer 🔢";
                case ENGLISH -> "English Explorer 📖";
            };

            newRewards.add(Reward.builder()
                    .childId(childId)
                    .type(RewardType.BADGE)
                    .name(badgeName)
                    .description("Completed your first " + subject.name().toLowerCase() + " lesson!")
                    .iconName("badge_" + subject.name().toLowerCase() + "_explorer")
                    .trigger("First " + subject.name().toLowerCase() + " lesson completed")
                    .earnedAt(LocalDateTime.now())
                    .build());
            log.info("Awarding {} badge to child {}", displayName, childId);
        }
    }

    private void checkTopicCompletionBadge(String childId, Lesson completedLesson,
                                            List<Reward> existing, List<Reward> newRewards) {
        List<Lesson> topicLessons = lessonRepository
                .findByChildIdAndSubjectOrderBySequenceOrder(childId, completedLesson.getSubject())
                .stream()
                .filter(l -> l.getTopicName().equals(completedLesson.getTopicName()))
                .toList();

        boolean allDone = topicLessons.stream()
                .allMatch(l -> l.getStatus() == LessonStatus.COMPLETED);

        if (allDone && topicLessons.size() > 0) {
            String badgeName = "TOPIC_" + completedLesson.getTopicName().toUpperCase().replace(" ", "_");
            boolean alreadyHas = existing.stream()
                    .anyMatch(r -> r.getName().equals(badgeName));

            if (!alreadyHas) {
                newRewards.add(Reward.builder()
                        .childId(childId)
                        .type(RewardType.BADGE)
                        .name(badgeName)
                        .description("Mastered: " + completedLesson.getTopicName())
                        .iconName("badge_topic_complete")
                        .trigger("All lessons completed for topic: " + completedLesson.getTopicName())
                        .earnedAt(LocalDateTime.now())
                        .build());
            }
        }
    }

    private void checkUnitMedals(String childId, Lesson completedLesson,
                                  List<Reward> existing, List<Reward> newRewards) {
        List<Lesson> unitLessons = lessonRepository
                .findByChildIdAndUnitNameOrderBySequenceOrder(childId, completedLesson.getUnitName());

        boolean allDone = unitLessons.stream()
                .allMatch(l -> l.getStatus() == LessonStatus.COMPLETED);

        if (allDone && unitLessons.size() > 0) {
            double avgStars = unitLessons.stream()
                    .filter(l -> l.getStarRating() != null)
                    .mapToInt(Lesson::getStarRating)
                    .average()
                    .orElse(0);

            String unitKey = completedLesson.getUnitName().toUpperCase().replace(" ", "_");

            if (avgStars >= 4.5) {
                awardMedal(childId, RewardType.MEDAL_GOLD, unitKey, completedLesson.getUnitName(),
                        existing, newRewards);
            } else if (avgStars >= 3.5) {
                awardMedal(childId, RewardType.MEDAL_SILVER, unitKey, completedLesson.getUnitName(),
                        existing, newRewards);
            } else if (avgStars >= 2.0) {
                awardMedal(childId, RewardType.MEDAL_BRONZE, unitKey, completedLesson.getUnitName(),
                        existing, newRewards);
            }
        }
    }

    private void awardMedal(String childId, RewardType medalType, String unitKey,
                             String unitName, List<Reward> existing, List<Reward> newRewards) {
        String medalName = medalType.name() + "_" + unitKey;
        boolean alreadyHas = existing.stream()
                .anyMatch(r -> r.getName().equals(medalName));

        if (!alreadyHas) {
            String tierName = switch (medalType) {
                case MEDAL_GOLD -> "Gold 🥇";
                case MEDAL_SILVER -> "Silver 🥈";
                case MEDAL_BRONZE -> "Bronze 🥉";
                default -> "";
            };

            newRewards.add(Reward.builder()
                    .childId(childId)
                    .type(medalType)
                    .name(medalName)
                    .description(tierName + " medal for " + unitName)
                    .iconName("medal_" + medalType.name().toLowerCase())
                    .trigger("Unit completed: " + unitName + " with " + tierName + " rating")
                    .earnedAt(LocalDateTime.now())
                    .build());
        }
    }

    private void checkSubjectTrophies(String childId, Subject subject,
                                       List<Reward> existing, List<Reward> newRewards) {
        List<Lesson> subjectLessons = lessonRepository
                .findByChildIdAndSubjectOrderBySequenceOrder(childId, subject);

        if (subjectLessons.isEmpty()) return;

        long completed = subjectLessons.stream()
                .filter(l -> l.getStatus() == LessonStatus.COMPLETED)
                .count();
        double pct = (double) completed / subjectLessons.size() * 100;

        // 50% trophy
        if (pct >= 50) {
            String trophyName = "HALFWAY_" + subject.name();
            boolean alreadyHas = existing.stream().anyMatch(r -> r.getName().equals(trophyName));
            if (!alreadyHas) {
                newRewards.add(Reward.builder()
                        .childId(childId)
                        .type(RewardType.TROPHY)
                        .name(trophyName)
                        .description("Halfway Hero in " + subject.name() + "!")
                        .iconName("trophy_halfway")
                        .trigger("50% of " + subject.name() + " lessons completed")
                        .earnedAt(LocalDateTime.now())
                        .build());
            }
        }

        // 100% trophy
        if (pct >= 100) {
            String trophyName = "CHAMPION_" + subject.name();
            boolean alreadyHas = existing.stream().anyMatch(r -> r.getName().equals(trophyName));
            if (!alreadyHas) {
                newRewards.add(Reward.builder()
                        .childId(childId)
                        .type(RewardType.TROPHY)
                        .name(trophyName)
                        .description(subject.name() + " Champion! 🏆")
                        .iconName("trophy_champion")
                        .trigger("100% of " + subject.name() + " lessons completed")
                        .earnedAt(LocalDateTime.now())
                        .build());
            }
        }
    }

    private RewardDTO toDTO(Reward reward) {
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
