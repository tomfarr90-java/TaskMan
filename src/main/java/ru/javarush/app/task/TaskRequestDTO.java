package ru.javarush.app.task;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;


public record TaskRequestDTO(
        @NotBlank(message = "Название задачи не может быть пустым")
        @Size(max = 100, message = "Название не должно превышать 100 символов")
        String title,
        @Size(max = 1000, message = "Описание слишком длинное, превышает 1000 символов")
        String description,
        @FutureOrPresent(message = "Дедлайн не может быть в прошлом")
        LocalDateTime dueDate
) {
    public TaskRequestDTO {
        if (title != null) {
            title = title.trim();
        }

        if (description != null) {
            description = description.trim();
        }
    }
}
