package business.appointment.controller;

import business.appointment.dto.request.EmployeeCreateRequest;
import business.appointment.dto.request.EmployeeServiceAssignRequest;
import business.appointment.dto.response.EmployeeResponse;
import business.appointment.service.BusinessService;
import business.appointment.service.EmployeeService;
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
@Tag(name = "Employee Management", description = "APIs for managing business employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final BusinessService businessService;

    // ==================== Employee Endpoints (Authenticated) ====================

    @PostMapping("/businesses/me/employees")
    @Operation(summary = "Create an employee", description = "Creates a new employee for the authenticated business")
    public ResponseEntity<EmployeeResponse> createEmployee(
            Authentication authentication,
            @Valid @RequestBody EmployeeCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        EmployeeResponse response = employeeService.createEmployee(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/businesses/me/employees")
    @Operation(summary = "Get all employees", description = "Retrieves all employees for the authenticated business")
    public ResponseEntity<List<EmployeeResponse>> getEmployees(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<EmployeeResponse> employees = employeeService.getEmployees(businessId);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/businesses/me/employees/{id}")
    @Operation(summary = "Get employee by ID", description = "Retrieves a specific employee")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        EmployeeResponse response = employeeService.getEmployeeById(businessId, id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/businesses/me/employees/{id}")
    @Operation(summary = "Update employee", description = "Updates an existing employee")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody EmployeeCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        EmployeeResponse response = employeeService.updateEmployee(businessId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/businesses/me/employees/{id}")
    @Operation(summary = "Delete employee", description = "Deletes an employee (soft delete)")
    public ResponseEntity<Void> deleteEmployee(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        employeeService.deleteEmployee(businessId, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/businesses/me/employees/{id}/services")
    @Operation(summary = "Assign services to employee", description = "Assigns services to an employee")
    public ResponseEntity<EmployeeResponse> assignServices(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody EmployeeServiceAssignRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        EmployeeResponse response = employeeService.assignServices(businessId, id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/businesses/me/services/{serviceId}/employees")
    @Operation(summary = "Get employees by service", description = "Retrieves all employees that can perform a specific service")
    public ResponseEntity<List<EmployeeResponse>> getEmployeesByService(
            Authentication authentication,
            @PathVariable Long serviceId) {
        Long businessId = Long.parseLong(authentication.getName());
        List<EmployeeResponse> employees = employeeService.getEmployeesByServiceId(businessId, serviceId);
        return ResponseEntity.ok(employees);
    }

    // ==================== Public Endpoints (for customers) ====================

    @GetMapping("/businesses/{code}/employees")
    @Operation(summary = "Get public employees", description = "Retrieves active employees for a business (public)")
    public ResponseEntity<List<EmployeeResponse>> getPublicEmployees(@PathVariable String code) {
        Long businessId = businessService.getBusinessByCode(code).getId();
        List<EmployeeResponse> employees = employeeService.getPublicEmployees(businessId);
        return ResponseEntity.ok(employees);
    }
}
