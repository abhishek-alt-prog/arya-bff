package com.arya.bff.model;

import com.arya.bff.model.enums.Difficulty;
import com.arya.bff.model.enums.LessonStatus;
import com.arya.bff.model.enums.QuestionType;
import com.arya.bff.model.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "lessons")
public class Lesson {

    @Id
    private String id;

    private String courseId;
    private String childId;
    private Subject subject;
    private String unitName;
    private String topicName;
    private int sequenceOrder;
    private Difficulty difficulty;

    // Lesson content
    private LessonContent content;

    // Assessment questions embedded in the lesson
    private List<Question> assessmentQuestions;

    @Builder.Default
    private LessonStatus status = LessonStatus.NOT_STARTED;

    private Integer starRating; // 1-5, null if not assessed
    private Integer xpEarned;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LessonContent {
        private String title;
        private String introduction; // Mascot greeting text
        private String audioUrl;
        private List<ContentSection> sections;
        private String summary; // Recap at the end
        private String summaryAudioUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContentSection {
        private String heading;
        private String body; // Main explanation text
        private String imageDescription; // Description for image generation
        private String imageUrl; // URL to the illustration
        private String audioUrl; // URL to the audio voiceover
        private String funFact; // Optional fun fact for engagement
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Question {
        private String id;
        private QuestionType type;
        private String questionText;
        private String audioUrl;
        private String hint; // Optional hint for the child

        // For MCQ
        private List<String> options;
        private int correctOptionIndex;

        // For DRAG_DROP
        private List<String> draggableItems;
        private List<String> dropTargets;
        private Map<String, String> correctMapping; // item -> target

        // For FILL_BLANK
        private String sentenceWithBlank; // e.g., "The sun is a ___"
        private String correctAnswer;
        private List<String> acceptableAnswers; // alternative correct answers
    }
}
