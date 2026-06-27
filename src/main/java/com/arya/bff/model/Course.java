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
@Document(collection = "courses")
public class Course {

    @Id
    private String id;

    private String childId;
    private Subject subject;
    private List<Unit> units;
    private String status; // ACTIVE, COMPLETED
    private LocalDateTime generatedAt;
    private LocalDateTime lastUpdatedAt;
    private String generatedByAgentVersion;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Unit {
        private String name;
        private List<String> topics;
        private List<String> difficultyRange;
        private int sequenceOrder;
        private boolean completed;
    }
}
