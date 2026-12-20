package com.sembako.inventory_system.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Username wajib diisi") String username,
            @NotBlank(message = "Password wajib diisi") String password
    ) {}

    public record LoginResponse(
            String username,
            String role,
            String status,
            String message
    ) {}

    public record UserInfoResponse(
            String username,
            String role
    ) {}
}
