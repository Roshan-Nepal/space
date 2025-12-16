package com.roshan.space.mapper;

import com.roshan.space.dto.auth.request.RegisterRequest;
import com.roshan.space.dto.auth.response.UserResponse;
import com.roshan.space.entity.User;

public class UserMapper {
    public static User toEntity(RegisterRequest request){
        return User.builder().name(request.name()).email(request.email()).password(request.password()).build();
    }
    public static UserResponse toResponse(User user){
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
