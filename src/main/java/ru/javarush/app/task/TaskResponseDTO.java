package ru.javarush.app.task;

import java.time.LocalDate;

public record TaskResponseDTO(Long id, String title, String description, LocalDate dueDate, TaskStatus status) { }
