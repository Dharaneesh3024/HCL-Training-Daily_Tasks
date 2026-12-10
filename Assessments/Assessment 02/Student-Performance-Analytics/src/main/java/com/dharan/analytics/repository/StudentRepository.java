package com.dharan.analytics.repository;

import com.dharan.analytics.model.Student;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    List<Student> findAll();
    Optional<Student> findById(int id);
}
