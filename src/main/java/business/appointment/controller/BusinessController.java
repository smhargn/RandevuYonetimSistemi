package business.appointment.controller;

import business.appointment.dto.request.BusinessLoginRequest;
import business.appointment.dto.request.BusinessRegisterRequest;
import business.appointment.dto.response.AuthResponse;
import business.appointment.dto.response.BusinessResponse;
import business.appointment.service.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
@Tag(name = "Business Management", description = "APIs for business registration and management")
public class BusinessController {

    private final BusinessService businessService;

    @PostMapping("/register")
    @Operation(summary = "Register a new business", description = "Creates a new business account with email, password and business code")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody BusinessRegisterRequest request) {
        AuthResponse response = businessService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Business login", description = "Authenticates a business and returns JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody BusinessLoginRequest request) {
        AuthResponse response = businessService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get business by code", description = "Retrieves business information using business code")
    public ResponseEntity<BusinessResponse> getBusinessByCode(@PathVariable String code) {
        BusinessResponse response = businessService.getBusinessByCode(code);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current business profile", description = "Retrieves the authenticated business's profile")
    public ResponseEntity<BusinessResponse> getCurrentBusiness(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        BusinessResponse response = businessService.getBusinessById(businessId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @Operation(summary = "Update business profile", description = "Updates the authenticated business's profile information")
    public ResponseEntity<BusinessResponse> updateBusiness(
            Authentication authentication,
            @Valid @RequestBody BusinessRegisterRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        BusinessResponse response = businessService.updateBusiness(businessId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    @Operation(summary = "Delete business account", description = "Deletes the authenticated business's account")
    public ResponseEntity<Void> deleteBusiness(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        businessService.deleteBusiness(businessId);
        return ResponseEntity.noContent().build();
    }
}
