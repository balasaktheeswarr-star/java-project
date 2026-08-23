package com.spicas.service;

import com.spicas.model.Student;
import com.spicas.model.User;
import com.spicas.repository.StudentRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentService {
    private StudentRepository studentRepository = new StudentRepository();

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public Student getById(int id) {
        return studentRepository.findById(id);
    }

    public Student getByRegNumber(String reg) {
        return studentRepository.findByRegNumber(reg);
    }

    public int create(Student s, User createdBy) {
        return studentRepository.save(s);
    }

    public void update(Student s, User updatedBy) {
        studentRepository.update(s);
    }

    public void delete(int id, User deletedBy) {
        studentRepository.delete(id);
    }

    public List<Student> search(String query) {
        return studentRepository.search(query);
    }

    public Map<String, Object> getProfile(int id) {
        Map<String, Object> profile = new HashMap<>();
        Student s = getById(id);
        if (s != null) {
            profile.put("student", s);
        }
        return profile;
    }
}
