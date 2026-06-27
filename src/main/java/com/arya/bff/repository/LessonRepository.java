package com.arya.bff.repository;

import com.arya.bff.model.Lesson;
import com.arya.bff.model.enums.LessonStatus;
import com.arya.bff.model.enums.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends MongoRepository<Lesson, String> {
    List<Lesson> findByChildIdAndSubjectOrderBySequenceOrder(String childId, Subject subject);
    List<Lesson> findByChildIdAndUnitNameOrderBySequenceOrder(String childId, String unitName);
    List<Lesson> findByCourseId(String courseId);
    List<Lesson> findByChildIdAndStatus(String childId, LessonStatus status);
    List<Lesson> findByChildId(String childId);
}
