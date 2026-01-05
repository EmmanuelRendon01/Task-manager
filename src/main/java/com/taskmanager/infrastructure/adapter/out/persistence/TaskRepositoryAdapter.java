package com.taskmanager.infrastructure.adapter.out.persistence;

import com.taskmanager.application.port.out.TaskRepositoryPort;
import com.taskmanager.domain.model.Task;
import com.taskmanager.infrastructure.adapter.out.persistence.repository.JpaTaskRepository;
import com.taskmanager.infrastructure.mapper.TaskMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final JpaTaskRepository jpaTaskRepository;
    private final TaskMapper taskMapper;

    public TaskRepositoryAdapter(JpaTaskRepository jpaTaskRepository, TaskMapper taskMapper) {
        this.jpaTaskRepository = jpaTaskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public Task save(Task task) {
        var entity = taskMapper.toEntity(task);
        var savedEntity = jpaTaskRepository.save(entity);
        return taskMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaTaskRepository.findById(id)
                .map(taskMapper::toDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return jpaTaskRepository.findByProjectId(projectId)
                .stream()
                .map(taskMapper::toDomain)
                .toList();
    }

    @Override
    public List<Task> findByProjectIdAndDeletedFalse(UUID projectId) {
        return jpaTaskRepository.findByProjectIdAndDeletedFalse(projectId)
                .stream()
                .map(taskMapper::toDomain)
                .toList();
    }

    @Override
    public List<Task> findActiveTasksByProjectId(UUID projectId) {
        return jpaTaskRepository.findActiveTasksByProjectId(projectId)
                .stream()
                .map(taskMapper::toDomain)
                .toList();
    }
}
