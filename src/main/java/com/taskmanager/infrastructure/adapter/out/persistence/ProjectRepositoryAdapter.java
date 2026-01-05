package com.taskmanager.infrastructure.adapter.out.persistence;

import com.taskmanager.application.port.out.ProjectRepositoryPort;
import com.taskmanager.domain.model.Project;
import com.taskmanager.infrastructure.adapter.out.persistence.repository.JpaProjectRepository;
import com.taskmanager.infrastructure.mapper.ProjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final JpaProjectRepository jpaProjectRepository;
    private final ProjectMapper projectMapper;

    public ProjectRepositoryAdapter(JpaProjectRepository jpaProjectRepository, ProjectMapper projectMapper) {
        this.jpaProjectRepository = jpaProjectRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public Project save(Project project) {
        var entity = projectMapper.toEntity(project);
        var savedEntity = jpaProjectRepository.save(entity);
        return projectMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaProjectRepository.findById(id)
                .map(projectMapper::toDomain);
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return jpaProjectRepository.findByOwnerId(ownerId)
                .stream()
                .map(projectMapper::toDomain)
                .toList();
    }

    @Override
    public List<Project> findByOwnerIdAndDeletedFalse(UUID ownerId) {
        return jpaProjectRepository.findByOwnerIdAndDeletedFalse(ownerId)
                .stream()
                .map(projectMapper::toDomain)
                .toList();
    }
}
