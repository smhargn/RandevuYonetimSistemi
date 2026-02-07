package business.appointment.controller;

import business.appointment.dto.request.AppointmentBookRequest;
import business.appointment.dto.response.AppointmentResponse;
import business.appointment.entity.Appointment;
import business.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment Management", description = "APIs for booking and managing appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "Book appointment", description = "Books an appointment for the authenticated user")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            Authentication authentication,
            @Valid @RequestBody AppointmentBookRequest request) {
        Long userId = Long.parseLong(authentication.getName());
        AppointmentResponse response = appointmentService.bookAppointment(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get user appointments", description = "Retrieves all appointments for the authenticated user with pagination")
    public ResponseEntity<Page<AppointmentResponse>> getUserAppointments(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Long userId = Long.parseLong(authentication.getName());
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AppointmentResponse> response = appointmentService.getUserAppointments(userId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/business")
    @Operation(summary = "Get business appointments", description = "Retrieves all appointments for the authenticated business with pagination")
    public ResponseEntity<Page<AppointmentResponse>> getBusinessAppointments(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Long businessId = Long.parseLong(authentication.getName());
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AppointmentResponse> response = appointmentService.getBusinessAppointments(businessId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update appointment status", description = "Updates the status of an appointment (business only)")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Appointment.AppointmentStatus status) {
        Long businessId = Long.parseLong(authentication.getName());
        AppointmentResponse response = appointmentService.updateAppointmentStatus(businessId, id, status);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel appointment", description = "Cancels an appointment (user only)")
    public ResponseEntity<Void> cancelAppointment(
            Authentication authentication,
            @PathVariable Long id) {
        Long userId = Long.parseLong(authentication.getName());
        appointmentService.cancelAppointment(userId, id);
        return ResponseEntity.noContent().build();
    }
}
