package com.arya.bff.controller;

import com.arya.bff.dto.RewardDTO;
import com.arya.bff.service.RewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/children/{childId}/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @GetMapping
    public ResponseEntity<List<RewardDTO>> getRewards(@PathVariable String childId) {
        return ResponseEntity.ok(rewardService.getRewardsForChild(childId));
    }
}
