package ru.javarush.app.task;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createTask() {
    }

    @Test
    void shouldReturnAllTasks() throws Exception {

        List<TaskResponseDTO> list = List.of(
                new TaskResponseDTO(1L,"Задача 1","1-ая задача", LocalDate.of(2026,12,15), TaskStatus.NEW),
                new TaskResponseDTO(2L,"Задача 2",null,LocalDate.of(2026,12,17), TaskStatus.IN_PROGRESS),
                new TaskResponseDTO(3L,"Задача 3", "Описание задачи",LocalDate.of(2026,12,25), TaskStatus.COMPLETED),
                new TaskResponseDTO(4L,"Задача 4", "Описание задачи 4", LocalDate.of(2026,12,26), TaskStatus.CANCELLED),
                new TaskResponseDTO(5L, "Задача 5",null, LocalDate.of(2026,12,27), TaskStatus.ON_HOLD));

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
                .andExpect(jsonPath("$[1].title").value("Задача 2"));
    }

    @Test
    void getTaskById() {
    }

    @Test
    void updateTask() {
    }

    @Test
    void updateTaskStatus() {
    }

    @Test
    void deleteTaskById() {
    }
}