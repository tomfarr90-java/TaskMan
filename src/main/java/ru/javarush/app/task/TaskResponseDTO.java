package ru.javarush.app.task;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponseDTO(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        boolean overdue,
        LocalDateTime createdAt,
        LocalDateTime completedAt) {}
