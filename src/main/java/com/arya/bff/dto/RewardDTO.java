package com.arya.bff.dto;

import com.arya.bff.model.enums.RewardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RewardDTO {
    private String id;
    private RewardType type;
    private String name;
    private String description;
    private String iconName;
    private LocalDateTime earnedAt;
}
