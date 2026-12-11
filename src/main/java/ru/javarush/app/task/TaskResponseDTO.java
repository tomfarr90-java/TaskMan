package ru.javarush.app.task;

import java.time.LocalDateTime;

public record TaskResponseDTO(Long id, String title, String description, LocalDateTime dueDate, TaskStatus status) { }
