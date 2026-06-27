package com.arya.bff.dto;

import com.arya.bff.model.enums.Difficulty;
import com.arya.bff.model.enums.LessonStatus;
import com.arya.bff.model.enums.Subject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonSummaryDTO {
    private String id;
    private Subject subject;
    private String unitName;
    private String topicName;
    private int sequenceOrder;
    private Difficulty difficulty;
    private LessonStatus status;
    private Integer starRating;
    private String contentTitle;
}
