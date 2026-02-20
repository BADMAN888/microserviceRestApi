package com.microservicerestapi.api.factories;


import com.microservicerestapi.api.dto.TaskDto;
import com.microservicerestapi.api.dto.TaskStateDto;
import com.microservicerestapi.store.entities.TaskEntity;
import com.microservicerestapi.store.entities.TaskStateEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskDtoFactory {
public TaskDto makeTaskDto(TaskEntity entity) {
    return TaskDto.builder()
            .id(entity.getId())
            .name(entity.getName())
            .createdAt(entity.getCreatedAt())
            .description(entity.getDescription())
            .build();
    }
}
