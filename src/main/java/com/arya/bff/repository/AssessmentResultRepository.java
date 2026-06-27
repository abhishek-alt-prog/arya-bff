package com.arya.bff.repository;

import com.arya.bff.model.AssessmentResult;
import com.arya.bff.model.enums.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AssessmentResultRepository extends MongoRepository<AssessmentResult, String> {
    List<AssessmentResult> findByChildId(String childId);
    List<AssessmentResult> findByChildIdAndSubject(String childId, Subject subject);
    List<AssessmentResult> findByChildIdAndSubmittedAtAfter(String childId, LocalDateTime after);
    List<AssessmentResult> findByLessonId(String lessonId);
}
