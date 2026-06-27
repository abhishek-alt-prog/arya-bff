package com.arya.bff.repository;

import com.arya.bff.model.Course;
import com.arya.bff.model.enums.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends MongoRepository<Course, String> {
    List<Course> findByChildId(String childId);
    Optional<Course> findByChildIdAndSubject(String childId, Subject subject);
}
