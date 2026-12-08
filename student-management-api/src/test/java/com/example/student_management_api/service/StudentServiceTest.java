package com.example.student_management_api.service;

import com.example.student_management_api.dto.StudentRequestDTO;
import com.example.student_management_api.dto.StudentResponseDTO;
import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.mapper.EntityMapper;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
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
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        EntityMapper mapper = new EntityMapper();
        studentService = new StudentService(studentRepository, courseRepository, mapper);
    }

    @Test
    void getAllStudents_returnsListOfStudentResponseDTOs() {
        Student student = new Student(1L, "Alice", "Smith", "alice@example.com", new HashSet<>());
        when(studentRepository.findAll()).thenReturn(List.of(student));

        List<StudentResponseDTO> result = studentService.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Alice", result.getFirst().firstName());
        assertEquals("alice@example.com", result.getFirst().email());
        verify(studentRepository).findAll();
    }

    @Test
    void getStudentById_whenFound_returnsStudentResponseDTO() {
        Student student = new Student(1L, "Alice", "Smith", "alice@example.com", new HashSet<>());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponseDTO result = studentService.getStudentById(1L);

        assertEquals(1L, result.id());
        assertEquals("Alice", result.firstName());
        assertEquals("Smith", result.lastName());
    }

    @Test
    void getStudentById_whenNotFound_throwsResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentById(99L));
    }

    @Test
    void createStudent_savesAndReturnsStudentResponseDTO() {
        StudentRequestDTO request = new StudentRequestDTO("Bob", "Jones", "bob@example.com");
        Student saved = new Student(1L, "Bob", "Jones", "bob@example.com", new HashSet<>());
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        StudentResponseDTO result = studentService.createStudent(request);

        assertEquals(1L, result.id());
        assertEquals("Bob", result.firstName());
        assertEquals("bob@example.com", result.email());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void updateStudent_whenFound_updatesAndReturnsDTO() {
        Student existing = new Student(1L, "Bob", "Jones", "bob@example.com", new HashSet<>());
        StudentRequestDTO request = new StudentRequestDTO("Bobby", "Jones", "bobby@example.com");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponseDTO result = studentService.updateStudent(1L, request);

        assertEquals("Bobby", result.firstName());
        assertEquals("bobby@example.com", result.email());
    }

    @Test
    void deleteStudent_whenFound_deletesEntity() {
        Student existing = new Student(1L, "Bob", "Jones", "bob@example.com", new HashSet<>());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(existing);
    }

    @Test
    void enrollStudentInCourse_addsCourseAndReturnsDTOWithCourseSummary() {
        Student student = new Student(1L, "Alice", "Smith", "alice@example.com", new HashSet<>());
        Course course = new Course(10L, "CS101", "Intro to CS", "Basics", new HashSet<>());

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponseDTO result = studentService.enrollStudentInCourse(1L, 10L);

        assertEquals(1, result.courses().size());
        assertEquals("CS101", result.courses().getFirst().code());
    }

    @Test
    void unenrollStudentFromCourse_removesCourseAndReturnsUpdatedDTO() {
        Student student = new Student(1L, "Alice", "Smith", "alice@example.com", new HashSet<>());
        Course course = new Course(10L, "CS101", "Intro to CS", "Basics", new HashSet<>());
        student.getCourses().add(course);
        course.getStudents().add(student);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponseDTO result = studentService.unenrollStudentFromCourse(1L, 10L);

        assertTrue(result.courses().isEmpty());
    }
}