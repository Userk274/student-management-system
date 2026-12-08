package com.example.student_management_api.service;

import com.example.student_management_api.dto.StudentRequestDTO;
import com.example.student_management_api.dto.StudentResponseDTO;
import com.example.student_management_api.exception.ResourceNotFoundException;
import com.example.student_management_api.mapper.EntityMapper;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EntityMapper entityMapper;

    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(entityMapper::toStudentResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return entityMapper.toStudentResponseDTO(student);
    }

    @Transactional(rollbackFor = Exception.class)
    public StudentResponseDTO createStudent(StudentRequestDTO request) {
        Student student = new Student();
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setCourses(new HashSet<>());

        Student savedStudent = studentRepository.save(student);
        return entityMapper.toStudentResponseDTO(savedStudent);
    }

    @Transactional(rollbackFor = Exception.class)
    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO request) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        existingStudent.setFirstName(request.firstName());
        existingStudent.setLastName(request.lastName());
        existingStudent.setEmail(request.email());

        Student updatedStudent = studentRepository.save(existingStudent);
        return entityMapper.toStudentResponseDTO(updatedStudent);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    @Transactional(rollbackFor = Exception.class)
    public StudentResponseDTO enrollStudentInCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        student.getCourses().add(course);
        Student savedStudent = studentRepository.save(student);
        return entityMapper.toStudentResponseDTO(savedStudent);
    }

    @Transactional(rollbackFor = Exception.class)
    public StudentResponseDTO unenrollStudentFromCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        student.getCourses().remove(course);
        Student savedStudent = studentRepository.save(student);
        return entityMapper.toStudentResponseDTO(savedStudent);
    }
}