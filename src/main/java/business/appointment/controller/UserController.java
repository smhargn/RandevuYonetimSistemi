package business.appointment.controller;

import business.appointment.dto.request.UserLoginRequest;
import business.appointment.dto.response.AuthResponse;
import business.appointment.dto.response.UserResponse;
import business.appointment.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for user authentication")
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates a user with phone number and business code (no password required)")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody UserLoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    @Operation(summary = "Get current user profile", description = "Retrieves the authenticated user's profile")
    public ResponseEntity<UserResponse> getProfile(Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves user information by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    @Operation(summary = "Update user profile", description = "Updates user profile information")
    public ResponseEntity<UserResponse> updateProfile(
            Authentication authentication,
            @RequestBody java.util.Map<String, String> request) {
        Long userId = Long.parseLong(authentication.getName());
        String name = request.get("name");
        String email = request.get("email");
        String birthdayStr = request.get("birthday");
        String preferredContactMethod = request.get("preferredContactMethod");

        java.time.LocalDate birthday = null;
        if (birthdayStr != null && !birthdayStr.isEmpty()) {
            birthday = java.time.LocalDate.parse(birthdayStr);
        }

        UserResponse response = userService.updateUserProfile(userId, name, email, birthday, preferredContactMethod);
        return ResponseEntity.ok(response);
    }
}
