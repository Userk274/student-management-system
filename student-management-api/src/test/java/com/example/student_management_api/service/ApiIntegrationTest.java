package com.example.student_management_api.service;

import com.example.student_management_api.dto.CourseRequestDTO;
import com.example.student_management_api.dto.StudentRequestDTO;
import com.example.student_management_api.repository.CourseRepository;
import com.example.student_management_api.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
        courseRepository.deleteAll();
    }

    @Test
    void fullStudentAndCourseCrudAndEnrollmentWorkflow_returnsDTOPayloads() throws Exception {
        // 1. Create Student via StudentRequestDTO
        StudentRequestDTO studentReq = new StudentRequestDTO("Jane", "Doe", "jane.doe@example.com");
        String studentResponseJson = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.courses").isArray())
                .andReturn().getResponse().getContentAsString();

        Long studentId = objectMapper.readTree(studentResponseJson).get("id").asLong();

        // 2. Get All Students & Get Student by ID
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"));

        // 3. Update Student via PUT
        StudentRequestDTO updateStudentReq = new StudentRequestDTO("Janet", "Doe", "janet.doe@example.com");
        mockMvc.perform(put("/api/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateStudentReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"))
                .andExpect(jsonPath("$.email").value("janet.doe@example.com"));

        // 4. Create Course via CourseRequestDTO
        CourseRequestDTO courseReq = new CourseRequestDTO("CS101", "Algorithms", "Core CS course");
        String courseResponseJson = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(courseReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CS101"))
                .andExpect(jsonPath("$.description").value("Core CS course"))
                .andReturn().getResponse().getContentAsString();

        Long courseId = objectMapper.readTree(courseResponseJson).get("id").asLong();

        // 5. Get All Courses & Update Course via PUT
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        CourseRequestDTO updateCourseReq = new CourseRequestDTO("CS101", "Data Structures & Algorithms", "Updated");
        mockMvc.perform(put("/api/courses/{id}", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateCourseReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Data Structures & Algorithms"));

        // 6. Enroll Student in Course & Verify Nested DTOs Without Recursion
        mockMvc.perform(post("/api/students/{studentId}/courses/{courseId}", studentId, courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses[0].code").value("CS101"));

        mockMvc.perform(get("/api/courses/{id}", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students[0].email").value("janet.doe@example.com"));

        // 7. Unenroll Student from Course
        mockMvc.perform(delete("/api/students/{studentId}/courses/{courseId}", studentId, courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses").isEmpty());

        // 8. Delete Student & Delete Course
        mockMvc.perform(delete("/api/students/{id}", studentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/courses/{id}", courseId))
                .andExpect(status().isNoContent());
    }

    @Test
    void createStudent_withInvalidInput_returns400BadRequest() throws Exception {
        StudentRequestDTO invalidReq = new StudentRequestDTO("", "Doe", "not-an-email");

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getNonExistentResources_returns404NotFound() throws Exception {
        mockMvc.perform(get("/api/students/{id}", 9999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/courses/{id}", 9999L))
                .andExpect(status().isNotFound());
    }
}