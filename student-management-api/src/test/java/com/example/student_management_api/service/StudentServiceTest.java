package com.example.student_management_api.service;

import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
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
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;
    private Course sampleCourse;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course(1L, "CS101", "Intro to CS", "Basics", new HashSet<>());
        sampleStudent = new Student(1L, "Alice", "Smith", "alice@example.com", new HashSet<>());
    }

    @Test
    void getAllStudents_Success() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> students = studentService.getAllStudents();

        assertEquals(1, students.size());
        assertEquals("Alice", students.get(0).getFirstName());
    }

    @Test
    void createStudent_Success() {
        when(studentRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(sampleStudent);

        Student created = studentService.createStudent(sampleStudent);

        assertNotNull(created);
        assertEquals("Alice", created.getFirstName());
        verify(studentRepository).save(sampleStudent);
    }

    @Test
    void createStudent_DuplicateEmail_ThrowsException() {
        when(studentRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> studentService.createStudent(sampleStudent));
        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentById_NotFound_ThrowsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentById(99L));
    }

    @Test
    void updateStudent_Success() {
        Student updatedDetails = new Student(1L, "Alicia", "Smith", "alice@example.com", new HashSet<>());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student updated = studentService.updateStudent(1L, updatedDetails);

        assertEquals("Alicia", updated.getFirstName());
        verify(studentRepository).save(sampleStudent);
    }

    @Test
    void deleteStudent_Success() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(sampleStudent);
    }

    @Test
    void enrollInCourse_Success() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student updated = studentService.enrollInCourse(1L, 1L);

        assertTrue(updated.getCourses().contains(sampleCourse));
    }

    @Test
    void unenrollFromCourse_Success() {
        sampleStudent.getCourses().add(sampleCourse);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student updated = studentService.unenrollFromCourse(1L, 1L);

        assertFalse(updated.getCourses().contains(sampleCourse));
    }
}