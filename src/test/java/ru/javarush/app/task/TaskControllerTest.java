package ru.javarush.app.task;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.javarush.app.common.exception.InvalidTaskStatusException;
import ru.javarush.app.common.exception.TaskNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @DisplayName("Статический метод для валидации полей TaskRequestDto")
    static Stream<Arguments> invalidTaskRequests() {
        TaskRequestDTO request1 = new TaskRequestDTO(" ", "описание", LocalDate.now().plusDays(5));
        TaskRequestDTO request2 = new TaskRequestDTO("a".repeat(101), null, LocalDate.now().plusDays(4));
        TaskRequestDTO request3 = new TaskRequestDTO("Заголовок2", "a".repeat(256), LocalDate.now().plusDays(3));
        TaskRequestDTO request4 = new TaskRequestDTO("Заголовок3", "", LocalDate.now().minusDays(1));
        return Stream.of(
                Arguments.of(request1, "title: Название задачи не может быть пустым"),
                Arguments.of(request2, "title: Название не должно превышать 100 символов"),
                Arguments.of(request3, "description: Описание не должно превышать 255 символов"),
                Arguments.of(request4, "dueDate: Дедлайн не может быть в прошлом")
        );
    }

    @Test
    void shouldCreateTask() throws Exception {
        LocalDate dueDate = LocalDate.now().plusDays(10);
        TaskRequestDTO requestDTO = new TaskRequestDTO(
                "Новая задача", null, dueDate);
        TaskResponseDTO responseDTO = new TaskResponseDTO(
                1L, "Новая задача", null, dueDate, TaskStatus.NEW);

        when(taskService.addTask(requestDTO)).thenReturn(responseDTO);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Новая задача"))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.status").value(TaskStatus.NEW.name()));
        verify(taskService).addTask(requestDTO);
    }

    @ParameterizedTest
    @MethodSource("invalidTaskRequests")
    void shouldReturnAValidationErrorWhenCreatingATask(TaskRequestDTO invalidRequest, String expectedMessage) throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnAllTasks() throws Exception {

        List<TaskResponseDTO> list = List.of(
                new TaskResponseDTO(1L, "Задача 1", "1-ая задача", LocalDate.of(2026, 12, 15), TaskStatus.NEW),
                new TaskResponseDTO(2L, "Задача 2", null, LocalDate.of(2026, 12, 17), TaskStatus.IN_PROGRESS));

        when(taskService.getAllTasks(null)).thenReturn(list);

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.size()").value(list.size()))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Задача 1"))
                .andExpect(jsonPath("$[0].description").value("1-ая задача"))
                .andExpect(jsonPath("$[0].dueDate").value("2026-12-15"))
                .andExpect(jsonPath("$[0].status").value("NEW"))

                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].title").value("Задача 2"))
                .andExpect(jsonPath("$[1].description").value(nullValue()))
                .andExpect(jsonPath("$[1].dueDate").value("2026-12-17"))
                .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"));
        verify(taskService).getAllTasks(null);
    }

    @Test
    void shouldReturnAllTasksByStatus() throws Exception {
        TaskStatus status = TaskStatus.NEW;

        List<TaskResponseDTO> list = List.of(
                new TaskResponseDTO(1L, "Задача 1", "1-ая задача", LocalDate.of(2026, 12, 15), status));

        when(taskService.getAllTasks(status)).thenReturn(list);

        mockMvc.perform(get("/api/tasks")
                        .param("status", status.name()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.size()").value(list.size()))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Задача 1"))
                .andExpect(jsonPath("$[0].description").value("1-ая задача"))
                .andExpect(jsonPath("$[0].dueDate").value("2026-12-15"))
                .andExpect(jsonPath("$[0].status").value(status.name()));
        verify(taskService).getAllTasks(status);
    }

    @Test
    void shouldReturnBadRequestWhenStatusInvalid() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Некорректное значение 'UNKNOWN' для параметра 'status'"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnTaskById() throws Exception {
        Long taskId = 1L;
        TaskResponseDTO responseDTO = new TaskResponseDTO(
                taskId, "Задача", "Описание", LocalDate.now().plusDays(5), TaskStatus.COMPLETED);

        when(taskService.getTaskById(taskId)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Задача"))
                .andExpect(jsonPath("$.description").value("Описание"))
                .andExpect(jsonPath("$.dueDate").value(LocalDate.now().plusDays(5).toString()))
                .andExpect(jsonPath("$.status").value(TaskStatus.COMPLETED.name()));

        verify(taskService).getTaskById(taskId);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenTaskNotExist() throws Exception {
        Long taskId = 999L;

        when(taskService.getTaskById(taskId)).thenThrow(new TaskNotFoundException("Задача с id: " + taskId + " не найдена"));
        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id: " + taskId + " не найдена"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(taskService).getTaskById(taskId);
    }

    @Test
    void shouldReturnBadRequestWhenArgumentIsInvalid() throws Exception {
        mockMvc.perform(get("/api/tasks/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Некорректное значение 'abc' для параметра 'id'"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verifyNoInteractions(taskService);
    }

    @Test
    void shouldUpdateTask() throws Exception {
        Long taskId = 1L;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskRequestDTO requestDTO = new TaskRequestDTO("Задача", "описание", dueDate);
        TaskResponseDTO responseDTO = new TaskResponseDTO(taskId, "Задача", "описание", dueDate, TaskStatus.NEW);

        when(taskService.updateTask(taskId, requestDTO)).thenReturn(responseDTO);

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Задача"))
                .andExpect(jsonPath("$.description").value("описание"))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.status").value(TaskStatus.NEW.name()));
        verify(taskService).updateTask(taskId, requestDTO);
    }

    @ParameterizedTest
    @MethodSource("invalidTaskRequests")
    void shouldReturnAValidationErrorWhenUpdateTask(TaskRequestDTO invalidRequest, String expectedMessage) throws Exception {
        mockMvc.perform(put("/api/tasks/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verifyNoInteractions(taskService);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenUpdateTask() throws Exception {
        Long taskId = 99L;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskRequestDTO requestDTO = new TaskRequestDTO("Задача", "описание", dueDate);

        when(taskService.updateTask(taskId, requestDTO)).thenThrow(new TaskNotFoundException("Задача с id: " + taskId + " не найдена"));

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id: " + taskId + " не найдена"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(taskService).updateTask(taskId, requestDTO);
    }

    @Test
    void shouldThrowInvalidTaskExceptionWhenUpdateTask() throws Exception {
        Long taskId = 1L;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskRequestDTO requestDTO = new TaskRequestDTO("Задача", "описание", dueDate);

        when(taskService.updateTask(taskId, requestDTO))
                .thenThrow(new InvalidTaskStatusException("Нельзя редактировать задачу в статусе " + TaskStatus.COMPLETED));

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Нельзя редактировать задачу в статусе " + TaskStatus.COMPLETED))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(taskService).updateTask(taskId, requestDTO);
    }

    @Test
    void shouldDeleteTaskById() throws Exception {
        Long taskId = 1L;
        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());
        verify(taskService).deleteTask(taskId);
    }

    @Test
    void shouldThrowTaskNotFoundExceptionWhenDeleteTask() throws Exception {
        Long taskId = 99L;
        doThrow(new TaskNotFoundException("Задача с id: " + taskId + " не найдена")).when(taskService).deleteTask(taskId);
        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id: " + taskId + " не найдена"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
        verify(taskService).deleteTask(taskId);
    }

    @Test
    void shouldUpdateTaskStatus() throws Exception {
        Long taskId = 1L;
        TaskStatusUpdateDto updatedStatus = new TaskStatusUpdateDto(TaskStatus.ON_HOLD);
        TaskResponseDTO responseDTO = new TaskResponseDTO(taskId,"Задача","описание",LocalDate.now().plusDays(5),updatedStatus.status());

        when(taskService.updateTaskStatus(taskId,updatedStatus.status())).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/tasks/{id}/status",taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedStatus)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Задача"))
                .andExpect(jsonPath("$.description").value("описание"))
                .andExpect(jsonPath("$.dueDate").value(LocalDate.now().plusDays(                                                5).toString()))
                .andExpect(jsonPath("$.status").value(updatedStatus.status().name()));
        verify(taskService.updateTaskStatus(taskId,updatedStatus.status()));
    }
}