package com.example.student_management_api.service;

import com.example.student_management_api.model.Student;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    @Test
    void getAllStudents_ReturnsSeededStudents() {
        ResponseEntity<Student[]> response = client().get()
                .uri("/api/students")
                .retrieve()
                .toEntity(Student[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 2);
    }

    @Test
    void createStudent_InvalidEmail_ReturnsBadRequest() {
        Student invalid = new Student(null, "Test", "User", "not-an-email", Set.of());

        assertThrows(HttpClientErrorException.BadRequest.class, () ->
                client().post()
                        .uri("/api/students")
                        .body(invalid)
                        .retrieve()
                        .toBodilessEntity()
        );
    }
}