package com.example.student_management_api.service;

import com.example.student_management_api.dto.CourseRequestDTO;
import com.example.student_management_api.dto.CourseResponseDTO;
import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.mapper.EntityMapper;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    private CourseService courseService;

    @BeforeEach
    void setUp() {
        EntityMapper mapper = new EntityMapper();
        courseService = new CourseService(courseRepository, mapper);
    }

    @Test
    void getAllCourses_returnsListOfCourseResponseDTOs() {
        Course course = new Course(1L, "CS101", "Intro to CS", "Fundamentals", new HashSet<>());
        when(courseRepository.findAll()).thenReturn(List.of(course));

        List<CourseResponseDTO> result = courseService.getAllCourses();

        assertEquals(1, result.size());
        assertEquals("CS101", result.getFirst().code());
        assertEquals("Intro to CS", result.getFirst().title());
        assertEquals("Fundamentals", result.getFirst().description());
    }

    @Test
    void getCourseById_whenFound_returnsCourseResponseDTO() {
        Course course = new Course(1L, "CS101", "Intro to CS", "Fundamentals", new HashSet<>());
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        CourseResponseDTO result = courseService.getCourseById(1L);

        assertEquals(1L, result.id());
        assertEquals("CS101", result.code());
    }

    @Test
    void getCourseById_whenNotFound_throwsResourceNotFoundException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.getCourseById(99L));
    }

    @Test
    void createCourse_savesAndReturnsCourseResponseDTO() {
        CourseRequestDTO request = new CourseRequestDTO("MATH201", "Calculus II", "Integration");
        Course saved = new Course(1L, "MATH201", "Calculus II", "Integration", new HashSet<>());
        when(courseRepository.save(any(Course.class))).thenReturn(saved);

        CourseResponseDTO result = courseService.createCourse(request);

        assertEquals(1L, result.id());
        assertEquals("MATH201", result.code());
        assertEquals("Integration", result.description());
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void updateCourse_whenFound_updatesAndReturnsDTO() {
        Course existing = new Course(1L, "MATH201", "Calculus II", "Old desc", new HashSet<>());
        CourseRequestDTO request = new CourseRequestDTO("MATH201", "Calculus II", "Updated desc");
        when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        CourseResponseDTO result = courseService.updateCourse(1L, request);

        assertEquals("Updated desc", result.description());
    }

    @Test
    void deleteCourse_whenFound_deletesEntity() {
        Course existing = new Course(1L, "MATH201", "Calculus II", "Desc", new HashSet<>());
        when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));

        courseService.deleteCourse(1L);

        verify(courseRepository).delete(existing);
    }
}