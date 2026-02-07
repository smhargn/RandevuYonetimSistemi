package business.appointment.controller;

import business.appointment.dto.request.ServiceCategoryCreateRequest;
import business.appointment.dto.request.ServiceCreateRequest;
import business.appointment.dto.response.ServiceCategoryResponse;
import business.appointment.dto.response.ServiceResponse;
import business.appointment.service.BusinessService;
import business.appointment.service.ServiceManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Service Management", description = "APIs for managing business services and categories")
public class ServiceController {

    private final ServiceManagementService serviceManagementService;
    private final BusinessService businessService;

    // ==================== Category Endpoints (Authenticated) ====================

    @PostMapping("/businesses/me/categories")
    @Operation(summary = "Create a service category", description = "Creates a new service category for the authenticated business")
    public ResponseEntity<ServiceCategoryResponse> createCategory(
            Authentication authentication,
            @Valid @RequestBody ServiceCategoryCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceCategoryResponse response = serviceManagementService.createCategory(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/businesses/me/categories")
    @Operation(summary = "Get all categories", description = "Retrieves all service categories for the authenticated business")
    public ResponseEntity<List<ServiceCategoryResponse>> getCategories(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<ServiceCategoryResponse> categories = serviceManagementService.getCategories(businessId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/businesses/me/categories/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieves a specific service category")
    public ResponseEntity<ServiceCategoryResponse> getCategoryById(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceCategoryResponse response = serviceManagementService.getCategoryById(businessId, id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/businesses/me/categories/{id}")
    @Operation(summary = "Update category", description = "Updates an existing service category")
    public ResponseEntity<ServiceCategoryResponse> updateCategory(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ServiceCategoryCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceCategoryResponse response = serviceManagementService.updateCategory(businessId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/businesses/me/categories/{id}")
    @Operation(summary = "Delete category", description = "Deletes a service category (soft delete)")
    public ResponseEntity<Void> deleteCategory(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        serviceManagementService.deleteCategory(businessId, id);
        return ResponseEntity.noContent().build();
    }

    // ==================== Service Endpoints (Authenticated) ====================

    @PostMapping("/businesses/me/services")
    @Operation(summary = "Create a service", description = "Creates a new service for the authenticated business")
    public ResponseEntity<ServiceResponse> createService(
            Authentication authentication,
            @Valid @RequestBody ServiceCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceResponse response = serviceManagementService.createService(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/businesses/me/services")
    @Operation(summary = "Get all services", description = "Retrieves all services for the authenticated business")
    public ResponseEntity<List<ServiceResponse>> getServices(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<ServiceResponse> services = serviceManagementService.getServices(businessId);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/businesses/me/services/{id}")
    @Operation(summary = "Get service by ID", description = "Retrieves a specific service")
    public ResponseEntity<ServiceResponse> getServiceById(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceResponse response = serviceManagementService.getServiceById(businessId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/businesses/me/categories/{categoryId}/services")
    @Operation(summary = "Get services by category", description = "Retrieves all services in a specific category")
    public ResponseEntity<List<ServiceResponse>> getServicesByCategory(
            Authentication authentication,
            @PathVariable Long categoryId) {
        Long businessId = Long.parseLong(authentication.getName());
        List<ServiceResponse> services = serviceManagementService.getServicesByCategory(businessId, categoryId);
        return ResponseEntity.ok(services);
    }

    @PutMapping("/businesses/me/services/{id}")
    @Operation(summary = "Update service", description = "Updates an existing service")
    public ResponseEntity<ServiceResponse> updateService(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ServiceCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        ServiceResponse response = serviceManagementService.updateService(businessId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/businesses/me/services/{id}")
    @Operation(summary = "Delete service", description = "Deletes a service (soft delete)")
    public ResponseEntity<Void> deleteService(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        serviceManagementService.deleteService(businessId, id);
        return ResponseEntity.noContent().build();
    }

    // ==================== Public Endpoints (for customers) ====================

    @GetMapping("/businesses/{code}/categories")
    @Operation(summary = "Get public categories", description = "Retrieves active categories for a business (public)")
    public ResponseEntity<List<ServiceCategoryResponse>> getPublicCategories(@PathVariable String code) {
        Long businessId = businessService.getBusinessByCode(code).getId();
        List<ServiceCategoryResponse> categories = serviceManagementService.getPublicCategories(businessId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/businesses/{code}/services")
    @Operation(summary = "Get public services", description = "Retrieves active services for a business (public)")
    public ResponseEntity<List<ServiceResponse>> getPublicServices(@PathVariable String code) {
        Long businessId = businessService.getBusinessByCode(code).getId();
        List<ServiceResponse> services = serviceManagementService.getPublicServices(businessId);
        return ResponseEntity.ok(services);
    }
}
