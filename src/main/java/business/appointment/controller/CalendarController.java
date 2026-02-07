package business.appointment.controller;

import business.appointment.dto.request.HolidayRequest;
import business.appointment.dto.request.TimeSlotOverrideRequest;
import business.appointment.dto.request.WorkingHoursRequest;
import business.appointment.dto.response.*;
import business.appointment.service.AvailabilityService;
import business.appointment.service.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Calendar Management", description = "APIs for managing working hours, holidays, and availability")
public class CalendarController {

    private final AvailabilityService availabilityService;
    private final BusinessService businessService;

    // ==================== Working Hours Endpoints ====================

    @GetMapping("/businesses/me/working-hours")
    @Operation(summary = "Get business working hours", description = "Retrieves weekly working hours template for the business")
    public ResponseEntity<List<WorkingHoursResponse>> getWorkingHours(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<WorkingHoursResponse> workingHours = availabilityService.getBusinessWorkingHours(businessId);
        return ResponseEntity.ok(workingHours);
    }

    @GetMapping("/businesses/me/employees/{employeeId}/working-hours")
    @Operation(summary = "Get employee working hours", description = "Retrieves weekly working hours template for a specific employee")
    public ResponseEntity<List<WorkingHoursResponse>> getEmployeeWorkingHours(
            Authentication authentication,
            @PathVariable Long employeeId) {
        Long businessId = Long.parseLong(authentication.getName());
        List<WorkingHoursResponse> workingHours = availabilityService.getEmployeeWorkingHours(businessId, employeeId);
        return ResponseEntity.ok(workingHours);
    }

    @PutMapping("/businesses/me/working-hours")
    @Operation(summary = "Update working hours", description = "Updates working hours for a specific day")
    public ResponseEntity<WorkingHoursResponse> updateWorkingHours(
            Authentication authentication,
            @Valid @RequestBody WorkingHoursRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        WorkingHoursResponse response = availabilityService.updateWorkingHours(businessId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/businesses/me/working-hours/bulk")
    @Operation(summary = "Update all working hours", description = "Updates working hours for multiple days at once")
    public ResponseEntity<List<WorkingHoursResponse>> updateAllWorkingHours(
            Authentication authentication,
            @Valid @RequestBody List<WorkingHoursRequest> requests) {
        Long businessId = Long.parseLong(authentication.getName());
        List<WorkingHoursResponse> responses = availabilityService.updateAllWorkingHours(businessId, requests);
        return ResponseEntity.ok(responses);
    }

    // ==================== Holiday Endpoints ====================

    @GetMapping("/businesses/me/holidays")
    @Operation(summary = "Get holidays", description = "Retrieves all holidays for the business")
    public ResponseEntity<List<HolidayResponse>> getHolidays(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<HolidayResponse> holidays = availabilityService.getHolidays(businessId);
        return ResponseEntity.ok(holidays);
    }

    @PostMapping("/businesses/me/holidays")
    @Operation(summary = "Create holiday", description = "Creates a new holiday or vacation day")
    public ResponseEntity<HolidayResponse> createHoliday(
            Authentication authentication,
            @Valid @RequestBody HolidayRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        HolidayResponse response = availabilityService.createHoliday(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/businesses/me/holidays/{id}")
    @Operation(summary = "Update holiday", description = "Updates an existing holiday")
    public ResponseEntity<HolidayResponse> updateHoliday(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody HolidayRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        HolidayResponse response = availabilityService.updateHoliday(businessId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/businesses/me/holidays/{id}")
    @Operation(summary = "Delete holiday", description = "Deletes a holiday (soft delete)")
    public ResponseEntity<Void> deleteHoliday(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        availabilityService.deleteHoliday(businessId, id);
        return ResponseEntity.noContent().build();
    }

    // ==================== Time Slot Override Endpoints ====================

    @GetMapping("/businesses/me/overrides")
    @Operation(summary = "Get time slot overrides", description = "Retrieves time slot overrides for a date range")
    public ResponseEntity<List<TimeSlotOverrideResponse>> getOverrides(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        List<TimeSlotOverrideResponse> overrides = availabilityService.getOverrides(businessId, startDate, endDate);
        return ResponseEntity.ok(overrides);
    }

    @PostMapping("/businesses/me/overrides")
    @Operation(summary = "Create time slot override", description = "Creates a special schedule override for a specific date")
    public ResponseEntity<TimeSlotOverrideResponse> createOverride(
            Authentication authentication,
            @Valid @RequestBody TimeSlotOverrideRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        TimeSlotOverrideResponse response = availabilityService.createOverride(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/businesses/me/overrides/{id}")
    @Operation(summary = "Delete time slot override", description = "Deletes a time slot override")
    public ResponseEntity<Void> deleteOverride(
            Authentication authentication,
            @PathVariable Long id) {
        Long businessId = Long.parseLong(authentication.getName());
        availabilityService.deleteOverride(businessId, id);
        return ResponseEntity.noContent().build();
    }

    // ==================== Calendar View Endpoint ====================

    @GetMapping("/businesses/me/calendar")
    @Operation(summary = "Get calendar view", description = "Retrieves calendar view with appointments for a date range")
    public ResponseEntity<List<CalendarDayResponse>> getCalendar(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        List<CalendarDayResponse> calendar = availabilityService.getCalendar(businessId, startDate, endDate);
        return ResponseEntity.ok(calendar);
    }

    // ==================== Public Availability Endpoint ====================

    @GetMapping("/businesses/{code}/availability")
    @Operation(summary = "Get public availability", description = "Retrieves available time slots for a business (public)")
    public ResponseEntity<AvailabilityResponse> getPublicAvailability(
            @PathVariable String code,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long serviceId) {
        Long businessId = businessService.getBusinessByCode(code).getId();
        AvailabilityResponse availability = availabilityService.getAvailability(businessId, date, serviceId);
        return ResponseEntity.ok(availability);
    }
}
