package com.microservicerestapi.api.controllers;

import com.microservicerestapi.api.dto.AskDto;
import com.microservicerestapi.api.exceptions.BadRequestException;
import com.microservicerestapi.api.dto.ProjectDto;
import com.microservicerestapi.api.exceptions.NotFoundException;
import com.microservicerestapi.api.factories.ProjectDtoFactory;
import com.microservicerestapi.store.entities.ProjectEntity;
import com.microservicerestapi.store.repositories.ProjectRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Transactional
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectController {

    ProjectRepository projectRepository;

    ProjectDtoFactory projectDtoFactory;

    ControllerHelper controllerHelper;

    public static final String FETCH_PROJECTS = "/api/projects";
    public static final String CREATE_PROJECT = "/api/projects";
    public static final String EDIT_PROJECT = "/api/projects/{project_id}";
    public static final String DELETE_PROJECT = "/api/projects/{project_id}";
    public static final String CREATE_OR_UPDATE_PROJECT = "/api/projects";

    @PutMapping(CREATE_OR_UPDATE_PROJECT)
    public ProjectDto createOrUpdateProject(
            @RequestParam(value = "project_id", required = false) Optional<Long> optionalProjectId,
            @RequestParam(value = "project_name", required = false) Optional<String> optionalProjectName) {

        optionalProjectName = optionalProjectName.filter(projectName -> !projectName.trim().isEmpty());

        boolean isCreate = !optionalProjectId.isPresent();

        if (isCreate && !optionalProjectName.isPresent()) {
            throw new BadRequestException("Project name can't be empty.");
        }

        final ProjectEntity project = optionalProjectId
                .map(controllerHelper::getProjectOrThrowException)
                .orElseGet(() -> ProjectEntity.builder().build());

        optionalProjectName
                .ifPresent(projectName -> {

                    projectRepository
                            .findByName(projectName)
                            .filter(anotherProject -> !Objects.equals(anotherProject.getId(), project.getId()))
                            .ifPresent(anotherProject -> {
                                throw new BadRequestException(
                                        String.format("Project \"%s\" already exists.", projectName)
                                );
                            });

                    project.setName(projectName);
                });

        final ProjectEntity savedProject = projectRepository.saveAndFlush(project);

        return projectDtoFactory.makeProjectDto(savedProject);
    }

    @GetMapping(FETCH_PROJECTS)
    public List<ProjectDto>  fetchProject(
            @RequestParam(value = "prefix_name", required = false)
            Optional<String> optionalPrefixName) {

        optionalPrefixName = optionalPrefixName.filter(prefixName -> !prefixName.isEmpty());

        Stream<ProjectEntity> projectStream = optionalPrefixName.map(projectRepository::streamAllByNameStartsWithIgnoreCase)
                .orElseGet(projectRepository::streamAll);

        return projectStream.map(projectDtoFactory::makeProjectDto)
                .collect(Collectors.toList());
    }

    @PostMapping(CREATE_PROJECT)
    public ProjectDto createProject(@RequestParam("project_name") String name) {

        if (name.trim().isEmpty()) {
            throw new BadRequestException("Project name cannot be empty");
        }

        projectRepository
                .findByName(name)
                .ifPresent(project -> {
                    throw new BadRequestException(String.format("Project %s already exists", name));
                });

        ProjectEntity project = projectRepository.saveAndFlush(
          ProjectEntity.builder()
                  .name(name)
                  .build()
        );
        return projectDtoFactory.makeProjectDto(project);
    }

    @PatchMapping(EDIT_PROJECT)
    public ProjectDto editProject(
                                @PathVariable("project_id") Long projectId,
                                @RequestParam("project_name") String name) {

        if (name.trim().isEmpty()) {
            throw new BadRequestException("Project name cannot be empty");
        }

        ProjectEntity project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException(String
                        .format("Project %s not found", projectId)));

        projectRepository
                .findByName(name)
                .filter(anotherProject -> !Objects.equals(anotherProject.getId(), projectId))
                .ifPresent(anotherProject -> {
                    throw new BadRequestException(String.format("Project %s already exists", name));
                });

        project.setName(name);
        project = projectRepository.saveAndFlush(project);

        return projectDtoFactory.makeProjectDto(project);
    }

        @DeleteMapping(DELETE_PROJECT)
                public AskDto deleteProject(@PathVariable("project_id") Long projectId){
            ProjectEntity project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException(String
                            .format("Project %s not found", projectId)));

            projectRepository.deleteById(projectId);

            return AskDto.makeDefault(true);


        }

    }




