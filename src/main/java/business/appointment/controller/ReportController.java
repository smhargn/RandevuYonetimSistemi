package business.appointment.controller;

import business.appointment.dto.response.*;
import business.appointment.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/businesses/me")
@RequiredArgsConstructor
@Tag(name = "Reports & Dashboard", description = "Analytics and reporting endpoints")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard/summary")
    @Operation(summary = "Get dashboard summary", description = "Get summary statistics for the business dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            Authentication authentication,
            @RequestParam(defaultValue = "MONTHLY") String period) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(reportService.getDashboardSummary(businessId, period));
    }

    @GetMapping("/reports/appointments")
    @Operation(summary = "Get appointments report", description = "Get detailed appointment statistics for a date range")
    public ResponseEntity<AppointmentReportResponse> getAppointmentsReport(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(reportService.getAppointmentReport(businessId, startDate, endDate));
    }

    @GetMapping("/reports/revenue")
    @Operation(summary = "Get revenue report", description = "Get revenue breakdown by date, service, and employee")
    public ResponseEntity<RevenueReportResponse> getRevenueReport(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(reportService.getRevenueReport(businessId, startDate, endDate));
    }

    @GetMapping("/reports/services")
    @Operation(summary = "Get service popularity report", description = "Get statistics about service usage and popularity")
    public ResponseEntity<ServicePopularityResponse> getServicePopularityReport(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(reportService.getServicePopularityReport(businessId, startDate, endDate));
    }

    @GetMapping("/reports/employees")
    @Operation(summary = "Get employee performance report", description = "Get performance statistics for employees")
    public ResponseEntity<EmployeePerformanceResponse> getEmployeePerformanceReport(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long businessId = Long.parseLong(authentication.getName());
        return ResponseEntity.ok(reportService.getEmployeePerformanceReport(businessId, startDate, endDate));
    }
}
