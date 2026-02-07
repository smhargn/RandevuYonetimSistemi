package business.appointment.service;

import business.appointment.dto.request.EmployeeCreateRequest;
import business.appointment.dto.request.EmployeeServiceAssignRequest;
import business.appointment.dto.response.EmployeeResponse;
import business.appointment.entity.Employee;
import business.appointment.entity.EmployeeServiceMapping;
import business.appointment.exception.BadRequestException;
import business.appointment.exception.EmployeeNotFoundException;
import business.appointment.exception.ServiceNotFoundException;
import business.appointment.repository.EmployeeRepository;
import business.appointment.repository.EmployeeServiceMappingRepository;
import business.appointment.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeServiceMappingRepository employeeServiceMappingRepository;
    private final ServiceRepository serviceRepository;

    public EmployeeResponse createEmployee(Long businessId, EmployeeCreateRequest request) {
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (employeeRepository.existsByBusinessIdAndEmail(businessId, request.getEmail())) {
                throw new BadRequestException("Bu e-posta adresine sahip bir çalışan zaten mevcut");
            }
        }

        Employee employee = Employee.builder()
                .businessId(businessId)
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .title(request.getTitle())
                .bio(request.getBio())
                .profileImageUrl(request.getProfileImageUrl())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        employee = employeeRepository.save(employee);

        // Assign services if provided
        if (request.getServiceIds() != null && !request.getServiceIds().isEmpty()) {
            assignServicesInternal(businessId, employee.getId(), request.getServiceIds());
        }

        return mapToEmployeeResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployees(Long businessId) {
        List<Employee> employees = employeeRepository.findByBusinessId(businessId);
        return employees.stream()
                .map(this::mapToEmployeeResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getActiveEmployees(Long businessId) {
        List<Employee> employees = employeeRepository.findActiveByBusinessId(businessId);
        return employees.stream()
                .map(this::mapToEmployeeResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long businessId, Long employeeId) {
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
        return mapToEmployeeResponse(employee);
    }

    public EmployeeResponse updateEmployee(Long businessId, Long employeeId, EmployeeCreateRequest request) {
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (employeeRepository.existsByBusinessIdAndEmailExcludingId(businessId, request.getEmail(), employeeId)) {
                throw new BadRequestException("Bu e-posta adresine sahip bir çalışan zaten mevcut");
            }
        }

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setTitle(request.getTitle());

        if (request.getBio() != null) {
            employee.setBio(request.getBio());
        }
        if (request.getProfileImageUrl() != null) {
            employee.setProfileImageUrl(request.getProfileImageUrl());
        }
        if (request.getDisplayOrder() != null) {
            employee.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getIsActive() != null) {
            employee.setIsActive(request.getIsActive());
        }

        employee = employeeRepository.save(employee);

        // Update service assignments if provided
        if (request.getServiceIds() != null) {
            employeeServiceMappingRepository.deleteByEmployeeId(employeeId);
            if (!request.getServiceIds().isEmpty()) {
                assignServicesInternal(businessId, employeeId, request.getServiceIds());
            }
        }

        return mapToEmployeeResponse(employee);
    }

    public void deleteEmployee(Long businessId, Long employeeId) {
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        // Remove service mappings
        employeeServiceMappingRepository.deleteByEmployeeId(employeeId);

        employee.setDeleted(true);
        employee.setDeletedAt(LocalDateTime.now());
        employeeRepository.save(employee);
    }

    public EmployeeResponse assignServices(Long businessId, Long employeeId, EmployeeServiceAssignRequest request) {
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        // Clear existing mappings and add new ones
        employeeServiceMappingRepository.deleteByEmployeeId(employeeId);

        if (request.getServiceIds() != null && !request.getServiceIds().isEmpty()) {
            assignServicesInternal(businessId, employeeId, request.getServiceIds());
        }

        return mapToEmployeeResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByServiceId(Long businessId, Long serviceId) {
        List<Long> employeeIds = employeeServiceMappingRepository.findEmployeeIdsByServiceId(serviceId);
        return employeeIds.stream()
                .map(id -> employeeRepository.findByIdAndBusinessId(id, businessId))
                .filter(opt -> opt.isPresent())
                .map(opt -> mapToEmployeeResponse(opt.get()))
                .collect(Collectors.toList());
    }

    // ==================== Public Methods (for customers) ====================

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getPublicEmployees(Long businessId) {
        return getActiveEmployees(businessId);
    }

    // ==================== Helper Methods ====================

    private void assignServicesInternal(Long businessId, Long employeeId, List<Long> serviceIds) {
        for (Long serviceId : serviceIds) {
            // Verify service belongs to the same business
            serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                    .orElseThrow(() -> new ServiceNotFoundException(serviceId));

            if (!employeeServiceMappingRepository.existsByEmployeeIdAndServiceId(employeeId, serviceId)) {
                EmployeeServiceMapping mapping = EmployeeServiceMapping.builder()
                        .employeeId(employeeId)
                        .serviceId(serviceId)
                        .build();
                employeeServiceMappingRepository.save(mapping);
            }
        }
    }

    private EmployeeResponse mapToEmployeeResponse(Employee employee) {
        List<Long> serviceIds = employeeServiceMappingRepository.findServiceIdsByEmployeeId(employee.getId());

        List<String> serviceNames = new ArrayList<>();
        for (Long serviceId : serviceIds) {
            serviceRepository.findByIdAndDeletedFalse(serviceId)
                    .ifPresent(service -> serviceNames.add(service.getName()));
        }

        return EmployeeResponse.builder()
                .id(employee.getId())
                .businessId(employee.getBusinessId())
                .name(employee.getName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .title(employee.getTitle())
                .bio(employee.getBio())
                .profileImageUrl(employee.getProfileImageUrl())
                .displayOrder(employee.getDisplayOrder())
                .isActive(employee.getIsActive())
                .serviceIds(serviceIds)
                .serviceNames(serviceNames)
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }
}
