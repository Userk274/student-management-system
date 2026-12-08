package com.example.student_management_api.config;

import com.example.student_management_api.model.Course;
import com.example.student_management_api.model.Student;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public void run(@NonNull String @NonNull ... args) {
        if (courseRepository.count() == 0) {
            Course cs101 = courseRepository.save(new Course(null, "CS101", "Intro to Computer Science", "Fundamentals of programming and algorithms", new HashSet<>()));
            Course java201 = courseRepository.save(new Course(null, "JAVA201", "Spring Boot Microservices", "Building REST APIs with Java and Spring", new HashSet<>()));
            Course web301 = courseRepository.save(new Course(null, "WEB301", "Modern Angular Development", "Reactive UIs with Angular and RxJS", new HashSet<>()));

            studentRepository.save(new Student(null, "Alice", "Johnson", "alice.johnson@example.com", new HashSet<>(Set.of(cs101, java201))));
            studentRepository.save(new Student(null, "Bob", "Martinez", "bob.martinez@example.com", new HashSet<>(Set.of(java201, web301))));
        }
    }
}