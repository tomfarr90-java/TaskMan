package ru.javarush.app.task;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Valid
public record TaskRequestDTO(
        @NotBlank(message = "Название задачи не может быть пустым")
        @Size(max = 100, message = "Название не должно превышать 100 символов")
        String title,
        @Size(max = 1000, message = "Описание слишком длинное, превышает 1000 символов")
        String description,
        @FutureOrPresent(message = "Дедлайн не можеть быть в прошлом")
        LocalDate dueDate
) {}
