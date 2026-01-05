package com.taskmanager.infrastructure.adapter.out.persistence.repository;

import com.taskmanager.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaTaskRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByProjectId(UUID projectId);

    List<TaskEntity> findByProjectIdAndDeletedFalse(UUID projectId);

    @Query("SELECT t FROM TaskEntity t WHERE t.projectId = :projectId AND t.completed = false AND t.deleted = false")
    List<TaskEntity> findActiveTasksByProjectId(@Param("projectId") UUID projectId);
}
