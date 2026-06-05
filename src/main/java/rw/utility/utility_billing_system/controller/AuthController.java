package rw.utility.utility_billing_system.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rw.utility.utility_billing_system.dto.AuthDtos.CreateUserRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.LoginRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.SignupRequest;
import rw.utility.utility_billing_system.dto.AuthDtos.UserStatusUpdateRequest;
import rw.utility.utility_billing_system.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @Operation(
            tags = {"NO AUTH - Authentication"},
            summary = "Register customer",
            description = "Public registration endpoint. It always creates an INACTIVE ROLE_CUSTOMER account and matching INACTIVE customer profile. The customer must wait for admin approval before login."
    )
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/login")
    @Operation(
            tags = {"NO AUTH - Authentication"},
            summary = "Login user",
            description = "Authenticates by email and password, then returns a JWT token to use in the Swagger Authorize dialog."
    )
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            tags = {"ADMIN - User Management"},
            summary = "List all users",
            description = "Administrative endpoint for reviewing all users, their roles, and whether they can currently log in."
    )
    public ResponseEntity<?> users() {
        return ResponseEntity.ok(authService.getUsers());
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            tags = {"ADMIN - User Management"},
            summary = "Get one user by ID",
            description = "Administrative endpoint for retrieving one platform user with their role and status."
    )
    public ResponseEntity<?> user(@PathVariable Long userId) {
        return ResponseEntity.ok(authService.getUser(userId));
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            tags = {"ADMIN - User Management"},
            summary = "Create staff user",
            description = "Protected admin endpoint for creating ADMIN, OPERATOR, or FINANCE users. Customer accounts are created through public signup or the Customer Management admin endpoint."
    )
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(authService.createUser(request));
    }

    @PatchMapping("/users/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            tags = {"ADMIN - User Management"},
            summary = "Activate or deactivate a user",
            description = "Lets an admin manage user access. INACTIVE users are blocked from authentication by Spring Security."
    )
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId, @Valid @RequestBody UserStatusUpdateRequest request) {
        return ResponseEntity.ok(authService.updateUserStatus(userId, request));
    }
}
