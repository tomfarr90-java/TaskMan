package ru.javarush.app.task;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import ru.javarush.app.common.TaskNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {
        return taskRepository.findAll().stream().map(taskMapper::toResponseDto).toList();
    }

    @Transactional
    public TaskResponseDTO addTask(TaskRequestDTO taskRequest) {
        Task task = taskMapper.toEntity(taskRequest);
        task.setStatus(TaskStatus.NEW);
        Task savedTask = taskRepository.save(task);
        return taskMapper.toResponseDto(savedTask);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id) {
       Optional<Task> task = taskRepository.findById(id).orElseThrow(()->new TaskNotFoundException("Task not found with id: " + id));
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
      if (!taskRepository.existsById(id)) {
          throw new  TaskNotFoundException("Task with id " + id + " not found");
      }
      taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toResponseDto)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
    }
}
