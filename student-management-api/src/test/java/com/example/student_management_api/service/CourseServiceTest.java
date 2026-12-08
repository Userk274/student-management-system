package com.example.student_management_api.service;

import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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

    @InjectMocks
    private CourseService courseService;

    private Course sampleCourse;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course(1L, "CS101", "Intro to CS", "Basics", new HashSet<>());
    }

    @Test
    void getAllCourses_Success() {
        when(courseRepository.findAll()).thenReturn(List.of(sampleCourse));

        List<Course> courses = courseService.getAllCourses();

        assertEquals(1, courses.size());
        assertEquals("CS101", courses.get(0).getCode());
    }

    @Test
    void createCourse_Success() {
        when(courseRepository.existsByCode("CS101")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);

        Course created = courseService.createCourse(sampleCourse);

        assertNotNull(created);
        assertEquals("CS101", created.getCode());
        verify(courseRepository).save(sampleCourse);
    }

    @Test
    void createCourse_DuplicateCode_ThrowsException() {
        when(courseRepository.existsByCode("CS101")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> courseService.createCourse(sampleCourse));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getCourseById_NotFound_ThrowsException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.getCourseById(99L));
    }

    @Test
    void updateCourse_Success() {
        Course updatedDetails = new Course(1L, "CS101", "Advanced CS", "Updated basics", new HashSet<>());
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course updated = courseService.updateCourse(1L, updatedDetails);

        assertEquals("Advanced CS", updated.getTitle());
        verify(courseRepository).save(sampleCourse);
    }

    @Test
    void deleteCourse_Success() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));

        courseService.deleteCourse(1L);

        verify(courseRepository).delete(sampleCourse);
    }

    @Test
    void deleteCourse_NotFound_ThrowsException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.deleteCourse(99L));
        verify(courseRepository, never()).delete(any());
    }
}