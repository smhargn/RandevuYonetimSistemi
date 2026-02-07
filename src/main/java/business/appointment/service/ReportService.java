package business.appointment.service;

import business.appointment.dto.response.*;
import business.appointment.repository.*;
import business.appointment.entity.Appointment;
import business.appointment.entity.Employee;
import business.appointment.entity.Service;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ReportService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final TimeSlotRepository timeSlotRepository;

    // ===== Dashboard Summary =====

    public DashboardSummaryResponse getDashboardSummary(Long businessId, String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate;
        LocalDateTime previousStartDate;

        switch (period.toUpperCase()) {
            case "DAILY":
                startDate = now.toLocalDate().atStartOfDay();
                previousStartDate = startDate.minusDays(1);
                break;
            case "WEEKLY":
                startDate = now.toLocalDate().minusDays(7).atStartOfDay();
                previousStartDate = startDate.minusDays(7);
                break;
            case "MONTHLY":
            default:
                startDate = now.toLocalDate().minusDays(30).atStartOfDay();
                previousStartDate = startDate.minusDays(30);
                break;
        }

        LocalDateTime endDate = now;

        // Current period stats
        Integer totalAppointments = appointmentRepository.countByBusinessIdAndDateRange(businessId, startDate, endDate);
        Integer pendingAppointments = appointmentRepository.countByBusinessIdAndStatusAndDateRange(
                businessId, Appointment.AppointmentStatus.PENDING, startDate, endDate);
        Integer confirmedAppointments = appointmentRepository.countByBusinessIdAndStatusAndDateRange(
                businessId, Appointment.AppointmentStatus.CONFIRMED, startDate, endDate);
        Integer cancelledAppointments = appointmentRepository.countByBusinessIdAndStatusAndDateRange(
                businessId, Appointment.AppointmentStatus.CANCELLED, startDate, endDate);

        // Customer stats
        Integer totalCustomers = appointmentRepository.countDistinctUsersByBusinessIdAndDateRange(businessId, startDate, endDate);
        Integer newCustomers = appointmentRepository.countNewUsersByBusinessIdAndDateRange(businessId, startDate);
        Integer returningCustomers = totalCustomers - (newCustomers != null ? newCustomers : 0);

        // Previous period for growth calculation
        Integer previousAppointments = appointmentRepository.countByBusinessIdAndDateRange(businessId, previousStartDate, startDate);
        Integer previousCustomers = appointmentRepository.countDistinctUsersByBusinessIdAndDateRange(businessId, previousStartDate, startDate);

        // Calculate growth rates
        Double appointmentGrowthRate = calculateGrowthRate(previousAppointments, totalAppointments);
        Double customerGrowthRate = calculateGrowthRate(previousCustomers, totalCustomers);

        // Revenue calculation
        List<Appointment> appointments = appointmentRepository.findByBusinessIdAndDateRange(businessId, startDate, endDate);
        BigDecimal totalRevenue = calculateRevenue(appointments, businessId);
        BigDecimal averageRevenue = totalAppointments > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalAppointments), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Previous period revenue
        List<Appointment> previousAppointmentsList = appointmentRepository.findByBusinessIdAndDateRange(businessId, previousStartDate, startDate);
        BigDecimal previousRevenue = calculateRevenue(previousAppointmentsList, businessId);
        Double revenueGrowthRate = calculateGrowthRate(previousRevenue, totalRevenue);

        // Employee stats
        List<Employee> employees = employeeRepository.findByBusinessId(businessId);
        Integer totalEmployees = employees.size();
        Integer activeEmployees = (int) employees.stream().filter(Employee::getIsActive).count();

        // Service stats
        List<Service> services = serviceRepository.findByBusinessId(businessId);
        Integer totalServices = services.size();

        // Most popular service
        String mostPopularService = null;
        Integer mostPopularServiceCount = 0;
        List<Object[]> serviceStats = appointmentRepository.countByServiceAndDateRange(businessId, startDate, endDate);
        if (!serviceStats.isEmpty()) {
            Object[] topService = serviceStats.get(0);
            Long serviceId = (Long) topService[0];
            mostPopularServiceCount = ((Long) topService[1]).intValue();
            mostPopularService = serviceRepository.findById(serviceId)
                    .map(Service::getName)
                    .orElse("Bilinmeyen Hizmet");
        }

        // Today's appointments
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        Integer todayAppointments = appointmentRepository.countByBusinessIdAndDateRange(businessId, todayStart, todayEnd);
        Integer upcomingAppointments = appointmentRepository.countByBusinessIdAndStatusAndDateRange(
                businessId, Appointment.AppointmentStatus.PENDING, todayStart, todayEnd);

        return DashboardSummaryResponse.builder()
                .period(period.toUpperCase())
                .totalAppointments(totalAppointments != null ? totalAppointments : 0)
                .pendingAppointments(pendingAppointments != null ? pendingAppointments : 0)
                .confirmedAppointments(confirmedAppointments != null ? confirmedAppointments : 0)
                .cancelledAppointments(cancelledAppointments != null ? cancelledAppointments : 0)
                .totalCustomers(totalCustomers != null ? totalCustomers : 0)
                .newCustomers(newCustomers != null ? newCustomers : 0)
                .returningCustomers(returningCustomers)
                .totalRevenue(totalRevenue)
                .averageRevenuePerAppointment(averageRevenue)
                .totalEmployees(totalEmployees)
                .activeEmployees(activeEmployees)
                .totalServices(totalServices)
                .mostPopularService(mostPopularService)
                .mostPopularServiceCount(mostPopularServiceCount)
                .appointmentGrowthRate(appointmentGrowthRate)
                .revenueGrowthRate(revenueGrowthRate)
                .customerGrowthRate(customerGrowthRate)
                .todayAppointments(todayAppointments != null ? todayAppointments : 0)
                .upcomingAppointments(upcomingAppointments != null ? upcomingAppointments : 0)
                .build();
    }

    // ===== Appointment Report =====

    public AppointmentReportResponse getAppointmentReport(Long businessId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Appointment> appointments = appointmentRepository.findByBusinessIdAndDateRange(businessId, start, end);

        Integer totalAppointments = appointments.size();
        Integer pendingCount = (int) appointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.PENDING).count();
        Integer confirmedCount = (int) appointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.CONFIRMED).count();
        Integer cancelledCount = (int) appointments.stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.CANCELLED).count();

        Double confirmationRate = totalAppointments > 0
                ? (confirmedCount * 100.0 / totalAppointments) : 0.0;
        Double cancellationRate = totalAppointments > 0
                ? (cancelledCount * 100.0 / totalAppointments) : 0.0;

        // Daily breakdown
        Map<LocalDate, List<Appointment>> byDate = appointments.stream()
                .collect(Collectors.groupingBy(a -> a.getCreatedAt().toLocalDate()));

        List<AppointmentReportResponse.DailyAppointments> dailyBreakdown = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            List<Appointment> dayAppointments = byDate.getOrDefault(date, List.of());
            dailyBreakdown.add(AppointmentReportResponse.DailyAppointments.builder()
                    .date(date)
                    .total(dayAppointments.size())
                    .pending((int) dayAppointments.stream()
                            .filter(a -> a.getStatus() == Appointment.AppointmentStatus.PENDING).count())
                    .confirmed((int) dayAppointments.stream()
                            .filter(a -> a.getStatus() == Appointment.AppointmentStatus.CONFIRMED).count())
                    .cancelled((int) dayAppointments.stream()
                            .filter(a -> a.getStatus() == Appointment.AppointmentStatus.CANCELLED).count())
                    .build());
        }

        // By status
        Map<String, Integer> byStatus = new HashMap<>();
        byStatus.put("PENDING", pendingCount);
        byStatus.put("CONFIRMED", confirmedCount);
        byStatus.put("CANCELLED", cancelledCount);

        // By day of week
        Map<String, Integer> byDayOfWeek = appointments.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCreatedAt().getDayOfWeek().toString(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

        return AppointmentReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalAppointments(totalAppointments)
                .pendingCount(pendingCount)
                .confirmedCount(confirmedCount)
                .cancelledCount(cancelledCount)
                .confirmationRate(Math.round(confirmationRate * 100.0) / 100.0)
                .cancellationRate(Math.round(cancellationRate * 100.0) / 100.0)
                .dailyBreakdown(dailyBreakdown)
                .byStatus(byStatus)
                .byDayOfWeek(byDayOfWeek)
                .build();
    }

    // ===== Revenue Report =====

    public RevenueReportResponse getRevenueReport(Long businessId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Appointment> appointments = appointmentRepository.findByBusinessIdAndDateRange(businessId, start, end);
        Map<Long, Service> servicesMap = getServicesMap(businessId);
        Map<Long, Employee> employeesMap = getEmployeesMap(businessId);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        Map<LocalDate, BigDecimal> dailyRevenue = new HashMap<>();
        Map<LocalDate, Integer> dailyCount = new HashMap<>();
        Map<Long, BigDecimal> serviceRevenue = new HashMap<>();
        Map<Long, Integer> serviceCount = new HashMap<>();
        Map<Long, BigDecimal> employeeRevenue = new HashMap<>();
        Map<Long, Integer> employeeCount = new HashMap<>();

        for (Appointment appointment : appointments) {
            if (appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) continue;

            BigDecimal price = BigDecimal.ZERO;
            if (appointment.getServiceId() != null && servicesMap.containsKey(appointment.getServiceId())) {
                price = servicesMap.get(appointment.getServiceId()).getPrice();
            }

            totalRevenue = totalRevenue.add(price);

            LocalDate date = appointment.getCreatedAt().toLocalDate();
            dailyRevenue.merge(date, price, BigDecimal::add);
            dailyCount.merge(date, 1, Integer::sum);

            if (appointment.getServiceId() != null) {
                serviceRevenue.merge(appointment.getServiceId(), price, BigDecimal::add);
                serviceCount.merge(appointment.getServiceId(), 1, Integer::sum);
            }

            if (appointment.getEmployeeId() != null) {
                employeeRevenue.merge(appointment.getEmployeeId(), price, BigDecimal::add);
                employeeCount.merge(appointment.getEmployeeId(), 1, Integer::sum);
            }
        }

        // Calculate averages
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal averageDaily = days > 0
                ? totalRevenue.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Find highest daily
        BigDecimal highestDaily = BigDecimal.ZERO;
        LocalDate highestDailyDate = null;
        for (Map.Entry<LocalDate, BigDecimal> entry : dailyRevenue.entrySet()) {
            if (entry.getValue().compareTo(highestDaily) > 0) {
                highestDaily = entry.getValue();
                highestDailyDate = entry.getKey();
            }
        }

        // Daily breakdown
        List<RevenueReportResponse.DailyRevenue> dailyBreakdown = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            dailyBreakdown.add(RevenueReportResponse.DailyRevenue.builder()
                    .date(date)
                    .revenue(dailyRevenue.getOrDefault(date, BigDecimal.ZERO))
                    .appointmentCount(dailyCount.getOrDefault(date, 0))
                    .build());
        }

        // Final copy for lambda usage
        final BigDecimal finalTotalRevenue = totalRevenue;

        // By service
        List<RevenueReportResponse.ServiceRevenue> byService = serviceRevenue.entrySet().stream()
                .map(entry -> {
                    Service service = servicesMap.get(entry.getKey());
                    return RevenueReportResponse.ServiceRevenue.builder()
                            .serviceId(entry.getKey())
                            .serviceName(service != null ? service.getName() : "Bilinmeyen Hizmet")
                            .revenue(entry.getValue())
                            .appointmentCount(serviceCount.get(entry.getKey()))
                            .percentage(finalTotalRevenue.compareTo(BigDecimal.ZERO) > 0
                                    ? entry.getValue().multiply(BigDecimal.valueOf(100))
                                            .divide(finalTotalRevenue, 2, RoundingMode.HALF_UP).doubleValue()
                                    : 0.0)
                            .build();
                })
                .sorted((a, b) -> b.getRevenue().compareTo(a.getRevenue()))
                .collect(Collectors.toList());

        // By employee
        List<RevenueReportResponse.EmployeeRevenue> byEmployee = employeeRevenue.entrySet().stream()
                .map(entry -> {
                    Employee employee = employeesMap.get(entry.getKey());
                    return RevenueReportResponse.EmployeeRevenue.builder()
                            .employeeId(entry.getKey())
                            .employeeName(employee != null ? employee.getName() : "Bilinmeyen Çalışan")
                            .revenue(entry.getValue())
                            .appointmentCount(employeeCount.get(entry.getKey()))
                            .percentage(finalTotalRevenue.compareTo(BigDecimal.ZERO) > 0
                                    ? entry.getValue().multiply(BigDecimal.valueOf(100))
                                            .divide(finalTotalRevenue, 2, RoundingMode.HALF_UP).doubleValue()
                                    : 0.0)
                            .build();
                })
                .sorted((a, b) -> b.getRevenue().compareTo(a.getRevenue()))
                .collect(Collectors.toList());

        return RevenueReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalRevenue(totalRevenue)
                .averageDaily(averageDaily)
                .highestDaily(highestDaily)
                .highestDailyDate(highestDailyDate)
                .dailyBreakdown(dailyBreakdown)
                .byService(byService)
                .byEmployee(byEmployee)
                .build();
    }

    // ===== Service Popularity Report =====

    public ServicePopularityResponse getServicePopularityReport(Long businessId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Appointment> appointments = appointmentRepository.findByBusinessIdAndDateRange(businessId, start, end);
        Map<Long, Service> servicesMap = getServicesMap(businessId);

        Integer totalAppointments = appointments.size();

        Map<Long, Integer> serviceCounts = new HashMap<>();
        Map<Long, BigDecimal> serviceRevenue = new HashMap<>();
        Map<Long, Set<Long>> serviceCustomers = new HashMap<>();

        for (Appointment appointment : appointments) {
            if (appointment.getServiceId() == null) continue;

            serviceCounts.merge(appointment.getServiceId(), 1, Integer::sum);

            Service service = servicesMap.get(appointment.getServiceId());
            if (service != null && appointment.getStatus() != Appointment.AppointmentStatus.CANCELLED) {
                serviceRevenue.merge(appointment.getServiceId(), service.getPrice(), BigDecimal::add);
            }

            serviceCustomers.computeIfAbsent(appointment.getServiceId(), k -> new HashSet<>())
                    .add(appointment.getUserId());
        }

        List<ServicePopularityResponse.ServiceStats> serviceStats = serviceCounts.entrySet().stream()
                .map(entry -> {
                    Service service = servicesMap.get(entry.getKey());
                    return ServicePopularityResponse.ServiceStats.builder()
                            .serviceId(entry.getKey())
                            .serviceName(service != null ? service.getName() : "Bilinmeyen Hizmet")
                            .categoryName(null) // Would need to join with category
                            .appointmentCount(entry.getValue())
                            .percentage(totalAppointments > 0
                                    ? (entry.getValue() * 100.0 / totalAppointments) : 0.0)
                            .totalRevenue(serviceRevenue.getOrDefault(entry.getKey(), BigDecimal.ZERO))
                            .uniqueCustomers(serviceCustomers.getOrDefault(entry.getKey(), Set.of()).size())
                            .averageRating(null) // For future use
                            .build();
                })
                .sorted((a, b) -> b.getAppointmentCount().compareTo(a.getAppointmentCount()))
                .collect(Collectors.toList());

        return ServicePopularityResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalAppointments(totalAppointments)
                .services(serviceStats)
                .build();
    }

    // ===== Employee Performance Report =====

    public EmployeePerformanceResponse getEmployeePerformanceReport(Long businessId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Appointment> appointments = appointmentRepository.findByBusinessIdAndDateRange(businessId, start, end);
        Map<Long, Employee> employeesMap = getEmployeesMap(businessId);
        Map<Long, Service> servicesMap = getServicesMap(businessId);

        Integer totalAppointments = appointments.size();

        Map<Long, Integer> employeeCounts = new HashMap<>();
        Map<Long, Integer> employeeCompleted = new HashMap<>();
        Map<Long, Integer> employeeCancelled = new HashMap<>();
        Map<Long, BigDecimal> employeeRevenue = new HashMap<>();
        Map<Long, Set<Long>> employeeCustomers = new HashMap<>();
        Map<Long, Map<Long, Integer>> employeeServices = new HashMap<>();

        for (Appointment appointment : appointments) {
            if (appointment.getEmployeeId() == null) continue;

            Long empId = appointment.getEmployeeId();
            employeeCounts.merge(empId, 1, Integer::sum);

            if (appointment.getStatus() == Appointment.AppointmentStatus.CONFIRMED) {
                employeeCompleted.merge(empId, 1, Integer::sum);
                if (appointment.getServiceId() != null) {
                    Service service = servicesMap.get(appointment.getServiceId());
                    if (service != null) {
                        employeeRevenue.merge(empId, service.getPrice(), BigDecimal::add);
                    }
                }
            } else if (appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
                employeeCancelled.merge(empId, 1, Integer::sum);
            }

            employeeCustomers.computeIfAbsent(empId, k -> new HashSet<>())
                    .add(appointment.getUserId());

            if (appointment.getServiceId() != null) {
                employeeServices.computeIfAbsent(empId, k -> new HashMap<>())
                        .merge(appointment.getServiceId(), 1, Integer::sum);
            }
        }

        List<EmployeePerformanceResponse.EmployeeStats> employeeStats = employeeCounts.entrySet().stream()
                .map(entry -> {
                    Long empId = entry.getKey();
                    Employee employee = employeesMap.get(empId);
                    Integer completed = employeeCompleted.getOrDefault(empId, 0);
                    Integer total = entry.getValue();

                    // Get top services
                    List<String> topServices = employeeServices.getOrDefault(empId, Map.of()).entrySet().stream()
                            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                            .limit(3)
                            .map(e -> {
                                Service s = servicesMap.get(e.getKey());
                                return s != null ? s.getName() : "Bilinmeyen Hizmet";
                            })
                            .collect(Collectors.toList());

                    return EmployeePerformanceResponse.EmployeeStats.builder()
                            .employeeId(empId)
                            .employeeName(employee != null ? employee.getName() : "Bilinmeyen Çalışan")
                            .appointmentCount(total)
                            .completedCount(completed)
                            .cancelledCount(employeeCancelled.getOrDefault(empId, 0))
                            .completionRate(total > 0 ? (completed * 100.0 / total) : 0.0)
                            .totalRevenue(employeeRevenue.getOrDefault(empId, BigDecimal.ZERO))
                            .uniqueCustomers(employeeCustomers.getOrDefault(empId, Set.of()).size())
                            .topServices(topServices)
                            .build();
                })
                .sorted((a, b) -> b.getAppointmentCount().compareTo(a.getAppointmentCount()))
                .collect(Collectors.toList());

        return EmployeePerformanceResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalAppointments(totalAppointments)
                .employees(employeeStats)
                .build();
    }

    // ===== Helper Methods =====

    private BigDecimal calculateRevenue(List<Appointment> appointments, Long businessId) {
        Map<Long, Service> servicesMap = getServicesMap(businessId);
        return appointments.stream()
                .filter(a -> a.getStatus() != Appointment.AppointmentStatus.CANCELLED)
                .filter(a -> a.getServiceId() != null)
                .map(a -> servicesMap.getOrDefault(a.getServiceId(), null))
                .filter(Objects::nonNull)
                .map(Service::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Double calculateGrowthRate(Integer previous, Integer current) {
        if (previous == null || previous == 0) {
            return current != null && current > 0 ? 100.0 : 0.0;
        }
        return ((current - previous) * 100.0 / previous);
    }

    private Double calculateGrowthRate(BigDecimal previous, BigDecimal current) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return current != null && current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Map<Long, Service> getServicesMap(Long businessId) {
        return serviceRepository.findByBusinessId(businessId).stream()
                .collect(Collectors.toMap(Service::getId, s -> s));
    }

    private Map<Long, Employee> getEmployeesMap(Long businessId) {
        return employeeRepository.findByBusinessId(businessId).stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));
    }
}
