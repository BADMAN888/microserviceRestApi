package com.microservicerestapi.api.factories;


import com.microservicerestapi.api.dto.ProjectDto;
import com.microservicerestapi.api.dto.TaskStateDto;
import com.microservicerestapi.store.entities.ProjectEntity;
import com.microservicerestapi.store.entities.TaskStateEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskStateDtoFactory {
public TaskStateDto makeTaskStateDto(TaskStateEntity entity) {
    return TaskStateDto.builder()
            .id(entity.getId())
            .name(entity.getName())
            .createdAt(entity.getCreatedAt())
            .ordinal(entity.getOrdinal())
            .build();
    }
}
