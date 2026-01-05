package com.taskmanager.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(min = 1, max = 200, message = "Task title must be between 1 and 200 characters")
        String title
) {
}
