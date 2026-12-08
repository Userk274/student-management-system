package com.example.student_management_api.config;

import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public void run(String... args) {
        if (courseRepository.count() == 0) {
            Course cs101 = courseRepository.save(new Course(null, "CS101", "Intro to Computer Science", "Fundamentals of programming and algorithms", Set.of()));
            Course java201 = courseRepository.save(new Course(null, "JAVA201", "Spring Boot Microservices", "Building REST APIs with Java and Spring", Set.of()));
            Course web301 = courseRepository.save(new Course(null, "WEB301", "Modern Angular Development", "Reactive UIs with Angular and RxJS", Set.of()));

            studentRepository.save(new Student(null, "Alice", "Johnson", "alice.johnson@example.com", Set.of(cs101, java201)));
            studentRepository.save(new Student(null, "Bob", "Martinez", "bob.martinez@example.com", Set.of(java201, web301)));
        }
    }
}