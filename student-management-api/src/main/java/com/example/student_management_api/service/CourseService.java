package com.example.student_management_api.service;

import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    @Transactional
    public Course createCourse(Course course) {
        if (courseRepository.existsByCode(course.getCode())) {
            throw new IllegalArgumentException("Course code already exists: " + course.getCode());
        }
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Course updated) {
        Course existing = getCourseById(id);
        if (!existing.getCode().equals(updated.getCode()) && courseRepository.existsByCode(updated.getCode())) {
            throw new IllegalArgumentException("Course code already exists: " + updated.getCode());
        }
        existing.setCode(updated.getCode());
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        return courseRepository.save(existing);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        for (Student student : course.getStudents()) {
            student.getCourses().remove(course);
        }
        courseRepository.delete(course);
    }
}