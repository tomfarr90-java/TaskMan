package ru.javarush.app.task;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import ru.javarush.app.common.exception.TaskNotFoundException;

import java.time.LocalDate;


@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponseDTO> getAllTasks(TaskStatus status, LocalDate dueDateFrom, LocalDate dueDateTo, Pageable pageable) {
        Page<Task> tasks = taskRepository.findAllWithFilters(status,dueDateFrom,dueDateTo,pageable);
        return tasks.map(taskMapper::toResponseDto);
    }

    @Transactional
    public TaskResponseDTO addTask(TaskRequestDTO taskRequest) {
        Task task = taskMapper.toEntity(taskRequest);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponseDto(savedTask);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO taskRequest) {
        Task existingTask = findTaskOrElseThrow(id);
        existingTask.validateEditable();
        taskMapper.updateEntityFromDto(taskRequest, existingTask);
        return taskMapper.toResponseDto(existingTask);
    }

    @Transactional
    public TaskResponseDTO updateTaskStatus(Long id, TaskStatus newStatus) {
        Task existingTask = findTaskOrElseThrow(id);
        existingTask.changeStatus(newStatus);
        return taskMapper.toResponseDto(existingTask);
    }

    @Transactional
    public void deleteTask(Long id) {
        Task existingTask = findTaskOrElseThrow(id);
        existingTask.validateDeletable();
        taskRepository.delete(existingTask);
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return taskMapper.toResponseDto(findTaskOrElseThrow(id));
    }

    private Task findTaskOrElseThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
