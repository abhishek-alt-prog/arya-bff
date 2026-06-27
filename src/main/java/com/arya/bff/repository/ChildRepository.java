package com.arya.bff.repository;

import com.arya.bff.model.Child;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChildRepository extends MongoRepository<Child, String> {
    Optional<Child> findByName(String name);
}
