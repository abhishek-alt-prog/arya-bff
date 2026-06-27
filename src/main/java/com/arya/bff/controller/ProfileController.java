package com.arya.bff.controller;

import com.arya.bff.dto.DashboardDTO;
import com.arya.bff.model.Child;
import com.arya.bff.repository.ChildRepository;
import com.arya.bff.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/children")
@RequiredArgsConstructor
public class ProfileController {

    private final ChildRepository childRepository;
    private final ProgressService progressService;

    @GetMapping("/{childId}/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard(@PathVariable String childId) {
        return ResponseEntity.ok(progressService.buildDashboard(childId));
    }

    @GetMapping("/{childId}/profile")
    public ResponseEntity<Child> getProfile(@PathVariable String childId) {
        return childRepository.findById(childId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{childId}/profile")
    public ResponseEntity<Child> updateProfile(@PathVariable String childId,
                                                @RequestBody Child updates) {
        return childRepository.findById(childId)
                .map(child -> {
                    if (updates.getAvatarId() != null) child.setAvatarId(updates.getAvatarId());
                    if (updates.getName() != null) child.setName(updates.getName());
                    child.setUpdatedAt(LocalDateTime.now());
                    return ResponseEntity.ok(childRepository.save(child));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Child> createChild(@RequestBody Child child) {
        child.setCreatedAt(LocalDateTime.now());
        child.setUpdatedAt(LocalDateTime.now());
        child.setLevel(1);
        child.setLevelTitle("Curious Beginner");
        child.setTotalXp(0);
        child.setCurrentStreak(0);
        child.setLongestStreak(0);
        return ResponseEntity.ok(childRepository.save(child));
    }
}
