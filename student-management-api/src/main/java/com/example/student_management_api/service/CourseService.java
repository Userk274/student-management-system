package com.example.student_management_api.service;

import com.example.student_management_api.dto.CourseRequestDTO;
import com.example.student_management_api.dto.CourseResponseDTO;
import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.mapper.EntityMapper;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EntityMapper entityMapper;

    @Transactional(readOnly = true)
    public List<CourseResponseDTO> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(entityMapper::toCourseResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return entityMapper.toCourseResponseDTO(course);
    }

    @Transactional(rollbackFor = Exception.class)
    public CourseResponseDTO createCourse(CourseRequestDTO request) {
        Course course = new Course();
        course.setCode(request.code());
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setStudents(new HashSet<>());

        Course savedCourse = courseRepository.save(course);
        return entityMapper.toCourseResponseDTO(savedCourse);
    }

    @Transactional(rollbackFor = Exception.class)
    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO request) {
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        existingCourse.setCode(request.code());
        existingCourse.setTitle(request.title());
        existingCourse.setDescription(request.description());

        Course updatedCourse = courseRepository.save(existingCourse);
        return entityMapper.toCourseResponseDTO(updatedCourse);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        courseRepository.delete(course);
    }
}