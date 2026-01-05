package com.taskmanager.infrastructure.mapper;

import com.taskmanager.domain.model.User;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserEntity toEntity(User user);

    User toDomain(UserEntity entity);
}
