package com.arya.bff.repository;

import com.arya.bff.model.Reward;
import com.arya.bff.model.enums.RewardType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardRepository extends MongoRepository<Reward, String> {
    List<Reward> findByChildId(String childId);
    List<Reward> findByChildIdAndType(String childId, RewardType type);
}
