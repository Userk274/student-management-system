package com.example.student_management_api.mapper;

import com.example.student_management_api.dto.CourseResponseDTO;
import com.example.student_management_api.dto.CourseSummaryDTO;
import com.example.student_management_api.dto.StudentResponseDTO;
import com.example.student_management_api.dto.StudentSummaryDTO;
import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class EntityMapper {

    public StudentResponseDTO toStudentResponseDTO(Student student) {
        List<CourseSummaryDTO> courses = (student.getCourses() == null)
                ? Collections.emptyList()
                : student.getCourses().stream()
                .map(this::toCourseSummaryDTO)
                .toList();

        return new StudentResponseDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                courses
        );
    }

    public CourseResponseDTO toCourseResponseDTO(Course course) {
        List<StudentSummaryDTO> students = (course.getStudents() == null)
                ? Collections.emptyList()
                : course.getStudents().stream()
                .map(this::toStudentSummaryDTO)
                .toList();

        return new CourseResponseDTO(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getDescription(),
                students
        );
    }

    private CourseSummaryDTO toCourseSummaryDTO(Course course) {
        return new CourseSummaryDTO(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getDescription()
        );
    }

    private StudentSummaryDTO toStudentSummaryDTO(Student student) {
        return new StudentSummaryDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail()
        );
    }
}