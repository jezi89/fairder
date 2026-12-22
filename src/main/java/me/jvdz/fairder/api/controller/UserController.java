package me.jvdz.fairder.api.controller;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        User user = userService.findOrCreateCurrentUser(authentication);
        return userMapper.toResponse(user);
    }
}

