package com.reloop.identity.api;

import com.reloop.identity.application.AuthService;
import com.reloop.identity.domain.RoleDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record RegisterDto(@NotBlank @Email String email, String phone, @NotBlank String fullName, @NotBlank String password) {}
    public record LoginDto(@NotBlank @Email String email, @NotBlank String password, UUID organizationId) {}
    public record SwitchOrgDto(UUID organizationId) {}
    public record RoleCatalogItem(String code, String ecosystem, String description) {}

    @PostMapping("/auth/register")
    public AuthService.AuthResponse register(@Valid @RequestBody RegisterDto dto) {
        return authService.register(new AuthService.RegisterRequest(dto.email(), dto.phone(), dto.fullName(), dto.password()));
    }

    @PostMapping("/auth/login")
    public AuthService.AuthResponse login(@Valid @RequestBody LoginDto dto) {
        return authService.login(new AuthService.LoginRequest(dto.email(), dto.password(), dto.organizationId()));
    }

    @PostMapping("/auth/switch-organization")
    public AuthService.AuthResponse switchOrganization(@RequestBody SwitchOrgDto dto) {
        return authService.switchOrganization(dto.organizationId());
    }

    @GetMapping("/auth/me")
    public AuthService.AuthResponse me() {
        return authService.getMe();
    }

    @GetMapping("/identity/roles")
    public List<RoleCatalogItem> listRoles() {
        return Arrays.stream(RoleDefinition.values())
                .map(r -> new RoleCatalogItem(r.name(), r.getEcosystem().name(), r.getDescription()))
                .toList();
    }
}
