package com.example.student_management_api.dto;

import java.util.List;

public record CourseResponseDTO(
        Long id,
        String code,
        String title,
        String description,
        List<StudentSummaryDTO> students
) {}