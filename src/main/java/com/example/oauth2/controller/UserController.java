package com.example.oauth2.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.oauth2.entity.User;
import com.example.oauth2.repository.UserRepository;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    @GetMapping("/all-user")
    public List<User> allUser() {
        return userRepository.findAll();
    }
}
