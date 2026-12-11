package ru.javarush.app.task;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import ru.javarush.app.common.exception.InvalidTaskStatusException;
import ru.javarush.app.common.exception.TaskNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(TaskStatus status) {
        List<Task> tasks = (status != null) ? taskRepository.findByStatus(status) : taskRepository.findAll();
        return tasks.stream().map(taskMapper::toResponseDto).toList();
    }

    @Transactional
    public TaskResponseDTO addTask(TaskRequestDTO taskRequest) {
        Task task = taskMapper.toEntity(taskRequest);
        task.setStatus(TaskStatus.NEW);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponseDto(savedTask);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO taskRequest) {
        Task updatedTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Задача с id: " + id + " не найдена"));

        if (updatedTask.getStatus() == TaskStatus.COMPLETED || updatedTask.getStatus() == TaskStatus.CANCELLED) {
            throw new InvalidTaskStatusException("Нельзя редактировать задачу в статусе " + updatedTask.getStatus());
        }

        taskMapper.updateEntityFromDto(taskRequest, updatedTask);
        Task savedTask = taskRepository.save(updatedTask);
        return taskMapper.toResponseDto(savedTask);
    }

    @Transactional
    public TaskResponseDTO updateTaskStatus(Long id, TaskStatus newStatus) {
        Task task = taskRepository.findById(id).
                orElseThrow(() -> new TaskNotFoundException("Задача с id: " + id + " не найдена"));

        if (!task.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidTaskStatusException("Нельзя перевести задачу из статуса " + task.getStatus() + " в " + newStatus);
        }
        if (newStatus == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        }

        task.setStatus(newStatus);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponseDto(savedTask);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Задача с id: " + id + " не найдена");
        }
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toResponseDto)
                .orElseThrow(() -> new TaskNotFoundException("Задача с id: " + id + " не найдена"));
    }
}
