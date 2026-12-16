package ru.javarush.app.task;

import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponseDTO toResponseDto(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.isOverdue(),
                task.getCreatedAt(),
                task.getCompletedAt()
        );
    }

    public Task toEntity(TaskRequestDTO requestDto) {
        Task task = new Task();
        task.setTitle(requestDto.title());
        task.setDescription(requestDto.description());
        task.setDueDate(requestDto.dueDate());
        return task;
    }

    public void updateEntityFromDto(TaskRequestDTO requestDto, Task task) {
        task.setTitle(requestDto.title());
        task.setDescription(requestDto.description());
        task.setDueDate(requestDto.dueDate());
    }
}
