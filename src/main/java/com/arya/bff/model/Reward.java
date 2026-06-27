package com.arya.bff.model;

import com.arya.bff.model.enums.RewardType;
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
@Document(collection = "rewards")
public class Reward {

    @Id
    private String id;

    private String childId;
    private RewardType type;
    private String name;
    private String description;
    private String iconName; // Reference to icon asset in the app
    private String trigger; // What earned this reward
    private LocalDateTime earnedAt;
}
