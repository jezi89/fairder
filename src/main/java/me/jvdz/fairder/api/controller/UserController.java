package me.jvdz.fairder.api.controller;

import jakarta.validation.Valid;

import me.jvdz.fairder.api.dtos.UserResponse;
import me.jvdz.fairder.api.dtos.UserStatusUpdateRequest;
import me.jvdz.fairder.api.entities.User;
import me.jvdz.fairder.api.mappers.UserMapper;
import me.jvdz.fairder.api.services.UserService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers(Authentication authentication) {
        return userService.findAllUsers(authentication).stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse updateStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UserStatusUpdateRequest request,
            Authentication authentication) {
        User updated = userService.updateStatus(userId, request.status(), authentication);
        return userMapper.toResponse(updated);
    }
}
