package ru.readinglist.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.readinglist.shared.dto.UserDto;
import ru.readinglist.user.dto.CreateUserRequest;
import ru.readinglist.user.dto.UserResponse;
import ru.readinglist.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "isAdmin", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(CreateUserRequest request);

    @Mapping(source = "active", target = "isActive")
    @Mapping(source = "admin", target = "isAdmin")
    UserResponse toResponse(User user);

    @Mapping(source = "active", target = "isActive")
    @Mapping(source = "admin", target = "isAdmin")
    UserDto toDto(User user);
}
