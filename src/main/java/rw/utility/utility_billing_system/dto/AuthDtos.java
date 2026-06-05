package rw.utility.utility_billing_system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.security.RoleName;

public class AuthDtos {
    public record SignupRequest(
            @Schema(example = "Customer User")
            @NotBlank @Size(min = 3, max = 120)
            @Pattern(regexp = "^[A-Za-z][A-Za-z\\s'-]{2,119}$", message = "Full names should contain letters and spaces only")
            String fullNames,

            @Schema(example = "customer@utility.rw")
            @NotBlank @Email @Size(max = 120)
            String email,

            @Schema(example = "+250788554557")
            @NotBlank
            @Pattern(regexp = "^(\\+250|0)?7[2389][0-9]{7}$", message = "Phone number must be a valid Rwanda phone format")
            String phoneNumber,

            @Schema(example = "1199780012345678")
            @NotBlank
            @Pattern(regexp = "^[0-9]{16}$", message = "National ID must be exactly 16 digits")
            String nationalId,

            @Schema(example = "Kigali, Gasabo, Kimironko")
            @NotBlank @Size(min = 5, max = 255)
            String address,

            @Schema(example = "ICEman123")
            @NotBlank
            @Size(min = 8, max = 64)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,64}$",
                    message = "Password must include uppercase, lowercase, and number")
            String password
    ) {}

    public record CreateUserRequest(
            @Schema(example = "Finance User")
            @NotBlank @Size(min = 3, max = 120)
            @Pattern(regexp = "^[A-Za-z][A-Za-z\\s'-]{2,119}$", message = "Full names should contain letters and spaces only")
            String fullNames,

            @Schema(example = "finance@utility.rw")
            @NotBlank @Email @Size(max = 120)
            String email,

            @Schema(example = "+250788554558")
            @NotBlank
            @Pattern(regexp = "^(\\+250|0)?7[2389][0-9]{7}$", message = "Phone number must be a valid Rwanda phone format")
            String phoneNumber,

            @Schema(example = "ICEman123")
            @NotBlank
            @Size(min = 8, max = 64)
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,64}$",
                    message = "Password must include uppercase, lowercase, and number")
            String password,

            @Schema(example = "ROLE_FINANCE")
            @NotNull
            RoleName role
    ) {}

    public record UserStatusUpdateRequest(
            @Schema(example = "INACTIVE", description = "Use ACTIVE to enable login and INACTIVE to block login")
            @NotNull
            Status status
    ) {}

    public record LoginRequest(
            @Schema(example = "admin@utility.rw")
            @NotBlank @Email @Size(max = 120)
            String email,
            @Schema(example = "ICEman123")
            @NotBlank @Size(min = 8, max = 64)
            String password
    ) {}

    @Schema(name = "AuthResponse", description = "JWT login or signup response")
    public record AuthResponse(
            @Schema(description = "Bearer token to paste in Swagger Authorize dialog")
            String token,
            @Schema(example = "admin@utility.rw")
            String email,
            @Schema(example = "ROLE_ADMIN")
            String role,
            @Schema(example = "ACTIVE")
            Status status,
            @Schema(example = "Login successful")
            String message
    ) {}

    @Schema(name = "UserResponse", description = "Administrative view of a platform user")
    public record UserResponse(
            Long id,
            String fullNames,
            String email,
            String phoneNumber,
            Status status,
            RoleName role
    ) {}
}
