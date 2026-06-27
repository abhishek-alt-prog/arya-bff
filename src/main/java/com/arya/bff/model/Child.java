package com.arya.bff.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "children")
public class Child {

    @Id
    private String id;

    private String name;
    private int age;
    private String avatarId;

    @Builder.Default
    private int level = 1;

    @Builder.Default
    private String levelTitle = "Curious Beginner";

    @Builder.Default
    private int totalXp = 0;

    @Builder.Default
    private int currentStreak = 0;

    @Builder.Default
    private int longestStreak = 0;

    private LocalDate lastActiveDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
