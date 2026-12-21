package com.abodebase.api.auth.controller;

import com.abodebase.api.auth.dto.AdminUserResponse;
import com.abodebase.api.auth.dto.UpdateUserStatusRequest;
import com.abodebase.api.auth.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(
        UserService userService
    ) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        return ResponseEntity.ok(
            userService.getAllUsers()
        );
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<AdminUserResponse> getUserById(
        @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
            userService.getUserById(id)
        );
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserStatusRequest request
    ) {

        return ResponseEntity.ok(
            userService.updateUserStatus(
                id,
                request.getEnabled()
            )
        );
    }
}