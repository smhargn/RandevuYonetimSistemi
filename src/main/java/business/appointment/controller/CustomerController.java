package business.appointment.controller;

import business.appointment.dto.request.CustomerNoteRequest;
import business.appointment.dto.request.CustomerTagRequest;
import business.appointment.dto.request.CustomerUpdateRequest;
import business.appointment.dto.response.AppointmentResponse;
import business.appointment.dto.response.CustomerDetailResponse;
import business.appointment.dto.response.CustomerNoteResponse;
import business.appointment.dto.response.CustomerTagResponse;
import business.appointment.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/me")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "CRM endpoints for managing customers")
public class CustomerController {

    private final CustomerService customerService;

    // ===== Customer List & Details =====

    @GetMapping("/customers")
    @Operation(summary = "Get all customers", description = "Get paginated list of customers who have made appointments")
    public ResponseEntity<Page<CustomerDetailResponse>> getCustomers(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long businessId = Long.parseLong(authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(customerService.getCustomers(businessId, pageable));
    }

    @GetMapping("/customers/{userId}")
    @Operation(summary = "Get customer details", description = "Get detailed information about a specific customer")
    public ResponseEntity<CustomerDetailResponse> getCustomerDetail(
            Authentication authentication,
            @PathVariable Long userId) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.getCustomerDetail(businessId, userId));
    }

    @PutMapping("/customers/{userId}")
    @Operation(summary = "Update customer", description = "Update customer information")
    public ResponseEntity<CustomerDetailResponse> updateCustomer(
            Authentication authentication,
            @PathVariable Long userId,
            @Valid @RequestBody CustomerUpdateRequest updateRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.updateCustomer(businessId, userId, updateRequest));
    }

    @GetMapping("/customers/{userId}/appointments")
    @Operation(summary = "Get customer appointments", description = "Get appointment history for a specific customer")
    public ResponseEntity<Page<AppointmentResponse>> getCustomerAppointments(
            Authentication authentication,
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long businessId = Long.parseLong(authentication.getName());
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(customerService.getCustomerAppointments(businessId, userId, pageable));
    }

    // ===== Customer Notes =====

    @GetMapping("/customers/{userId}/notes")
    @Operation(summary = "Get customer notes", description = "Get all notes for a specific customer")
    public ResponseEntity<List<CustomerNoteResponse>> getCustomerNotes(
            Authentication authentication,
            @PathVariable Long userId) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.getCustomerNotes(businessId, userId));
    }

    @PostMapping("/customers/{userId}/notes")
    @Operation(summary = "Create customer note", description = "Add a new note for a customer")
    public ResponseEntity<CustomerNoteResponse> createNote(
            Authentication authentication,
            @PathVariable Long userId,
            @Valid @RequestBody CustomerNoteRequest noteRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.createNote(businessId, userId, noteRequest, "Business"));
    }

    @PutMapping("/customers/{userId}/notes/{noteId}")
    @Operation(summary = "Update customer note", description = "Update an existing note")
    public ResponseEntity<CustomerNoteResponse> updateNote(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long noteId,
            @Valid @RequestBody CustomerNoteRequest noteRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.updateNote(businessId, noteId, noteRequest));
    }

    @DeleteMapping("/customers/{userId}/notes/{noteId}")
    @Operation(summary = "Delete customer note", description = "Delete an existing note")
    public ResponseEntity<Void> deleteNote(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long noteId) {
        Long businessId = Long.parseLong(authentication.getName());
        customerService.deleteNote(businessId, noteId);
        return ResponseEntity.noContent().build();
    }

    // ===== Customer Tags =====

    @GetMapping("/tags")
    @Operation(summary = "Get all tags", description = "Get all customer tags for the business")
    public ResponseEntity<List<CustomerTagResponse>> getTags(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.getTags(businessId));
    }

    @PostMapping("/tags")
    @Operation(summary = "Create tag", description = "Create a new customer tag")
    public ResponseEntity<CustomerTagResponse> createTag(
            Authentication authentication,
            @Valid @RequestBody CustomerTagRequest tagRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.createTag(businessId, tagRequest));
    }

    @PutMapping("/tags/{tagId}")
    @Operation(summary = "Update tag", description = "Update an existing tag")
    public ResponseEntity<CustomerTagResponse> updateTag(
            Authentication authentication,
            @PathVariable Long tagId,
            @Valid @RequestBody CustomerTagRequest tagRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.updateTag(businessId, tagId, tagRequest));
    }

    @DeleteMapping("/tags/{tagId}")
    @Operation(summary = "Delete tag", description = "Delete an existing tag")
    public ResponseEntity<Void> deleteTag(
            Authentication authentication,
            @PathVariable Long tagId) {
        Long businessId = Long.parseLong(authentication.getName());
        customerService.deleteTag(businessId, tagId);
        return ResponseEntity.noContent().build();
    }

    // ===== Customer Tag Assignments =====

    @GetMapping("/customers/{userId}/tags")
    @Operation(summary = "Get customer tags", description = "Get all tags assigned to a customer")
    public ResponseEntity<List<CustomerTagResponse>> getCustomerTags(
            Authentication authentication,
            @PathVariable Long userId) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.getCustomerTags(businessId, userId));
    }

    @PostMapping("/customers/{userId}/tags/{tagId}")
    @Operation(summary = "Assign tag to customer", description = "Assign a tag to a customer")
    public ResponseEntity<Void> assignTagToCustomer(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long tagId) {
        Long businessId = Long.parseLong(authentication.getName());
        customerService.assignTagToCustomer(businessId, userId, tagId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/customers/{userId}/tags/{tagId}")
    @Operation(summary = "Remove tag from customer", description = "Remove a tag from a customer")
    public ResponseEntity<Void> removeTagFromCustomer(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long tagId) {
        Long businessId = Long.parseLong(authentication.getName());
        customerService.removeTagFromCustomer(businessId, userId, tagId);
        return ResponseEntity.noContent().build();
    }

    // ===== Birthday Customers =====

    @GetMapping("/customers/birthdays")
    @Operation(summary = "Get birthday customers", description = "Get customers with birthdays in a specific month")
    public ResponseEntity<List<CustomerDetailResponse>> getBirthdayCustomers(
            Authentication authentication,
            @RequestParam int month) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(customerService.getCustomersByBirthdayMonth(businessId, month));
    }
}
