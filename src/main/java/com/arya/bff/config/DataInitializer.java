package com.arya.bff.config;

import com.arya.bff.model.Child;
import com.arya.bff.repository.ChildRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Seeds the database with Arya's profile on first startup.
 * Subsequent runs are idempotent — skips if profile already exists.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ChildRepository childRepository;

    @Override
    public void run(String... args) {
        if (childRepository.count() > 0) {
            Child existing = childRepository.findAll().get(0);
            log.info("Child profile already exists: {} (id={})", existing.getName(), existing.getId());
            return;
        }

        Child arya = Child.builder()
                .name("Arya")
                .age(7)
                .avatarId("owl_default")
                .level(1)
                .levelTitle("Curious Beginner")
                .totalXp(0)
                .currentStreak(0)
                .longestStreak(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Child saved = childRepository.save(arya);
        log.info("✅ Created initial child profile: {} (id={})", saved.getName(), saved.getId());
        log.info("📋 Use this Child ID for the agent: {}", saved.getId());
    }
}
