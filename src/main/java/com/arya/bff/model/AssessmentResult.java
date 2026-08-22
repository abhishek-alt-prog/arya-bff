package com.arya.bff.model;

import com.arya.bff.model.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "assessment_results")
public class AssessmentResult {

    @Id
    private String id;

    private String lessonId;
    private String childId;
    private Subject subject;
    private String unitName;
    private String topicName;
    private List<AnswerRecord> answers;
    private int score;
    private int totalQuestions;
    private int starRating; // 1-5
    private int xpEarned;
    private LocalDateTime submittedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerRecord {
        private String questionId;
        private String givenAnswer;
        private String correctAnswer;
        private boolean correct;
        private Integer timeSpentSeconds;
    }
}
