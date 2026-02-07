package business.appointment.controller;

import business.appointment.dto.request.BranchCreateRequest;
import business.appointment.dto.response.BranchResponse;
import business.appointment.service.BranchService;
import business.appointment.service.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses/me")
@RequiredArgsConstructor
@Tag(name = "Branch Management", description = "Endpoints for managing business branches")
public class BranchController {

    private final BranchService branchService;
    private final BusinessService businessService;

    // ===== Authenticated Business Endpoints =====

    @GetMapping("/branches")
    @Operation(summary = "Get all branches", description = "Get all branches for the authenticated business")
    public ResponseEntity<List<BranchResponse>> getBranches(Authentication authentication) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(branchService.getBranches(businessId));
    }

    @GetMapping("/branches/{branchId}")
    @Operation(summary = "Get branch by ID", description = "Get a specific branch by ID")
    public ResponseEntity<BranchResponse> getBranchById(
            Authentication authentication,
            @PathVariable Long branchId) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(branchService.getBranchById(businessId, branchId));
    }

    @PostMapping("/branches")
    @Operation(summary = "Create branch", description = "Create a new branch for the business")
    public ResponseEntity<BranchResponse> createBranch(
            Authentication authentication,
            @Valid @RequestBody BranchCreateRequest branchRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(branchService.createBranch(businessId, branchRequest));
    }

    @PutMapping("/branches/{branchId}")
    @Operation(summary = "Update branch", description = "Update an existing branch")
    public ResponseEntity<BranchResponse> updateBranch(
            Authentication authentication,
            @PathVariable Long branchId,
            @Valid @RequestBody BranchCreateRequest branchRequest) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(branchService.updateBranch(businessId, branchId, branchRequest));
    }

    @DeleteMapping("/branches/{branchId}")
    @Operation(summary = "Delete branch", description = "Delete a branch (soft delete)")
    public ResponseEntity<Void> deleteBranch(
            Authentication authentication,
            @PathVariable Long branchId) {
        Long businessId = Long.parseLong(authentication.getName());
        branchService.deleteBranch(businessId, branchId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/branches/{branchId}/set-main")
    @Operation(summary = "Set as main branch", description = "Set a branch as the main branch")
    public ResponseEntity<BranchResponse> setAsMainBranch(
            Authentication authentication,
            @PathVariable Long branchId) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(branchService.setAsMain(businessId, branchId));
    }

    // ===== Public Endpoints =====

    @GetMapping("/branches-public/{businessCode}")
    @Operation(summary = "Get public branches", description = "Get active branches for a business (public)")
    public ResponseEntity<List<BranchResponse>> getPublicBranches(@PathVariable String businessCode) {
        Long businessId = businessService.getBusinessByCode(businessCode).getId();
        return ResponseEntity.ok(branchService.getActiveBranches(businessId));
    }

    @GetMapping("/branches-public/by-code/{branchCode}")
    @Operation(summary = "Get branch by code", description = "Get branch details by branch code (public)")
    public ResponseEntity<BranchResponse> getBranchByCode(@PathVariable String branchCode) {
        return ResponseEntity.ok(branchService.getBranchByCode(branchCode));
    }
}
