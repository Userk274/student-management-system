package com.example.student_management_api.dto;

public record CourseSummaryDTO(
        Long id,
        String code,
        String title,
        String description
) {}