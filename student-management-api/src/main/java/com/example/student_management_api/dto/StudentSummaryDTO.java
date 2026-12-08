package com.example.student_management_api.dto;

public record StudentSummaryDTO(
        Long id,
        String firstName,
        String lastName,
        String email
) {}