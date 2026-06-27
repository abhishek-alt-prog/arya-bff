package com.arya.bff.repository;

import com.arya.bff.model.Progress;
import com.arya.bff.model.enums.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressRepository extends MongoRepository<Progress, String> {
    List<Progress> findByChildId(String childId);
    List<Progress> findByChildIdAndSubject(String childId, Subject subject);
    Optional<Progress> findByChildIdAndSubjectAndTopicName(String childId, Subject subject, String topicName);
}
