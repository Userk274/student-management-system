package com.example.student_management_api.service;

import com.example.student_management_api.dto.StudentRequestDTO;
import com.example.student_management_api.dto.StudentResponseDTO;
import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.mapper.EntityMapper;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EntityMapper mapper;

    public StudentService(StudentRepository studentRepository,
                          CourseRepository courseRepository,
                          EntityMapper mapper) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(mapper::toStudentResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return mapper.toStudentResponseDTO(student);
    }

    public StudentResponseDTO createStudent(StudentRequestDTO request) {
        Student student = new Student();
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        return mapper.toStudentResponseDTO(studentRepository.save(student));
    }

    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        return mapper.toStudentResponseDTO(studentRepository.save(student));
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    public StudentResponseDTO enrollStudentInCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        student.getCourses().add(course);
        course.getStudents().add(student);
        return mapper.toStudentResponseDTO(studentRepository.save(student));
    }

    public StudentResponseDTO unenrollStudentFromCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        student.getCourses().remove(course);
        course.getStudents().remove(student);
        return mapper.toStudentResponseDTO(studentRepository.save(student));
    }
}