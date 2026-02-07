package business.appointment.controller;

import business.appointment.dto.request.TimeSlotCreateRequest;
import business.appointment.dto.response.TimeSlotResponse;
import business.appointment.service.TimeSlotService;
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
@RequestMapping("/api/businesses/me/slots")
@RequiredArgsConstructor
@Tag(name = "Time Slot Management", description = "APIs for managing appointment time slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    @PostMapping
    @Operation(summary = "Create time slot", description = "Creates a new time slot for the authenticated business")
    public ResponseEntity<TimeSlotResponse> createTimeSlot(
            Authentication authentication,
            @Valid @RequestBody TimeSlotCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        TimeSlotResponse response = timeSlotService.createTimeSlot(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get business time slots", description = "Retrieves all time slots for the authenticated business")
    public ResponseEntity<List<TimeSlotResponse>> getBusinessSlots(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        List<TimeSlotResponse> response = timeSlotService.getBusinessSlots(businessId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{slotId}")
    @Operation(summary = "Update time slot", description = "Updates an existing time slot")
    public ResponseEntity<TimeSlotResponse> updateTimeSlot(
            Authentication authentication,
            @PathVariable Long slotId,
            @RequestBody TimeSlotCreateRequest request) {
        Long businessId = Long.parseLong(authentication.getName());
        TimeSlotResponse response = timeSlotService.updateTimeSlot(businessId, slotId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{slotId}")
    @Operation(summary = "Delete time slot", description = "Deletes a time slot (soft delete)")
    public ResponseEntity<Void> deleteTimeSlot(
            Authentication authentication,
            @PathVariable Long slotId) {
        Long businessId = Long.parseLong(authentication.getName());
        timeSlotService.deleteTimeSlot(businessId, slotId);
        return ResponseEntity.noContent().build();
    }
}
