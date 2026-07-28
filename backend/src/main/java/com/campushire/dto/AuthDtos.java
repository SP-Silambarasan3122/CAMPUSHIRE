package com.campushire.dto;
import com.campushire.model.Role;
import jakarta.validation.constraints.*;
public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotNull Role role
    ) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthResponse(String token, Long id, String name, String email, Role role) {}
}
