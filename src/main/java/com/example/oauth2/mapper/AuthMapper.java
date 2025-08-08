package com.example.oauth2.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.oauth2.dto.response.auth.LoginResponse;
import com.example.oauth2.dto.response.auth.RegisterResponse;
import com.example.oauth2.entity.User;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    @Mapping(source = "emailVerified", target = "is_email_verified")
    RegisterResponse toRegisterResponse(User user);

    @Mapping(source = "id", target = "userId")
    LoginResponse toLoginResponse(User user);
}