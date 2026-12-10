package ru.javarush.app.task;

import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateDto(@NotNull(message = "Статус не может быть null") TaskStatus status) {}
