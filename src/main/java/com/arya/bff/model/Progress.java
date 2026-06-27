package com.arya.bff.model;

import com.arya.bff.model.enums.Difficulty;
import com.arya.bff.model.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "progress")
public class Progress {

    @Id
    private String id;

    private String childId;
    private Subject subject;
    private String unitName;
    private String topicName;

    @Builder.Default
    private double masteryScore = 0.0; // 0.0 to 5.0 (average star rating)

    @Builder.Default
    private int lessonsCompleted = 0;

    private int lessonsTotal;
    private Difficulty currentDifficulty;
    private LocalDateTime lastAssessedAt;
}
