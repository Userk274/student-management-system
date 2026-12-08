package com.example.student_management_api.dto;

import jakarta.validation.constraints.NotBlank;

public record CourseRequestDTO(
        @NotBlank(message = "Course code is required")
        String code,

        @NotBlank(message = "Course title is required")
        String title,

        String description
) {}