package business.appointment.controller;

import business.appointment.dto.response.TimeSlotResponse;
import business.appointment.service.TimeSlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Public API", description = "Public APIs accessible without authentication")
public class PublicController {

    private final TimeSlotService timeSlotService;

    @GetMapping("/businesses/{code}/slots")
    @Operation(summary = "Get available slots by business code", description = "Retrieves all available time slots for a business using its code")
    public ResponseEntity<List<TimeSlotResponse>> getAvailableSlotsByCode(@PathVariable String code) {
        List<TimeSlotResponse> response = timeSlotService.getAvailableSlotsByBusinessCode(code);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/businesses/{code}/slots/date")
    @Operation(summary = "Get available slots by business code and date", description = "Retrieves available time slots for a specific date")
    public ResponseEntity<List<TimeSlotResponse>> getAvailableSlotsByDate(
            @PathVariable String code,
            @RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        List<TimeSlotResponse> response = timeSlotService.getAvailableSlotsByDate(code, localDate);
        return ResponseEntity.ok(response);
    }
}
