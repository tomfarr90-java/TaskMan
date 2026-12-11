package ru.javarush.app.common.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.javarush.app.task.TaskStatus;

@Component
public class StringToTaskStatusConverter implements Converter<String, TaskStatus> {

    @Override
    public TaskStatus convert(String source) {
        if (source.isBlank()) {
            return null;
        }
        return TaskStatus.valueOf(source.trim().toUpperCase());
    }
}
