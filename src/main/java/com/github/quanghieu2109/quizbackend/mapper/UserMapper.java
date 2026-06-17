package com.github.quanghieu2109.quizbackend.mapper;

import com.github.quanghieu2109.quizbackend.dto.request.AddParticipantRequest;
import com.github.quanghieu2109.quizbackend.dto.request.RegisterRequest;
import com.github.quanghieu2109.quizbackend.dto.response.UserResponse;
import com.github.quanghieu2109.quizbackend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    User toUser(RegisterRequest request);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    User toUser(AddParticipantRequest request);
    UserResponse toUserResponse(User user);

    List<UserResponse> toUserResponseList(List<User> users);
}
