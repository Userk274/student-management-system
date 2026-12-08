package com.example.student_management_api.dto;

import java.util.List;

public record StudentResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        List<CourseSummaryDTO> courses
) {}