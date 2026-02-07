package business.appointment.service;

import business.appointment.dto.request.ServiceCategoryCreateRequest;
import business.appointment.dto.request.ServiceCreateRequest;
import business.appointment.dto.response.ServiceCategoryResponse;
import business.appointment.dto.response.ServiceResponse;
import business.appointment.entity.Service;
import business.appointment.entity.ServiceCategory;
import business.appointment.exception.BadRequestException;
import business.appointment.exception.ServiceNotFoundException;
import business.appointment.repository.ServiceCategoryRepository;
import business.appointment.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Transactional
public class ServiceManagementService {

    private final ServiceCategoryRepository categoryRepository;
    private final ServiceRepository serviceRepository;

    // ==================== Category Operations ====================

    public ServiceCategoryResponse createCategory(Long businessId, ServiceCategoryCreateRequest request) {
        if (categoryRepository.existsByBusinessIdAndName(businessId, request.getName())) {
            throw new BadRequestException("Bu isimde bir kategori zaten mevcut");
        }

        ServiceCategory category = ServiceCategory.builder()
                .businessId(businessId)
                .name(request.getName())
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        category = categoryRepository.save(category);
        return mapToCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getCategories(Long businessId) {
        List<ServiceCategory> categories = categoryRepository.findByBusinessId(businessId);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getActiveCategories(Long businessId) {
        List<ServiceCategory> categories = categoryRepository.findActiveByBusinessId(businessId);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ServiceCategoryResponse getCategoryById(Long businessId, Long categoryId) {
        ServiceCategory category = categoryRepository.findByIdAndBusinessId(categoryId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));
        return mapToCategoryResponse(category);
    }

    public ServiceCategoryResponse updateCategory(Long businessId, Long categoryId, ServiceCategoryCreateRequest request) {
        ServiceCategory category = categoryRepository.findByIdAndBusinessId(categoryId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));

        if (categoryRepository.existsByBusinessIdAndNameExcludingId(businessId, request.getName(), categoryId)) {
            throw new BadRequestException("Bu isimde bir kategori zaten mevcut");
        }

        category.setName(request.getName());
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }

        category = categoryRepository.save(category);
        return mapToCategoryResponse(category);
    }

    public void deleteCategory(Long businessId, Long categoryId) {
        ServiceCategory category = categoryRepository.findByIdAndBusinessId(categoryId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));

        if (serviceRepository.existsByCategoryId(categoryId)) {
            throw new BadRequestException("Bu kategoride hizmet bulunan kategori silinemez. Lütfen önce hizmetleri silin veya taşıyın.");
        }

        category.setDeleted(true);
        category.setDeletedAt(LocalDateTime.now());
        categoryRepository.save(category);
    }

    // ==================== Service Operations ====================

    public ServiceResponse createService(Long businessId, ServiceCreateRequest request) {
        if (serviceRepository.existsByBusinessIdAndName(businessId, request.getName())) {
            throw new BadRequestException("Bu isimde bir hizmet zaten mevcut");
        }

        if (request.getCategoryId() != null) {
            categoryRepository.findByIdAndBusinessId(request.getCategoryId(), businessId)
                    .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));
        }

        Service service = Service.builder()
                .businessId(businessId)
                .categoryId(request.getCategoryId())
                .name(request.getName())
                .description(request.getDescription())
                .duration(request.getDuration())
                .price(request.getPrice())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        service = serviceRepository.save(service);
        return mapToServiceResponse(service);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getServices(Long businessId) {
        List<Service> services = serviceRepository.findByBusinessId(businessId);
        return services.stream()
                .map(this::mapToServiceResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getActiveServices(Long businessId) {
        List<Service> services = serviceRepository.findActiveByBusinessId(businessId);
        return services.stream()
                .map(this::mapToServiceResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getServicesByCategory(Long businessId, Long categoryId) {
        categoryRepository.findByIdAndBusinessId(categoryId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));

        List<Service> services = serviceRepository.findByCategoryId(categoryId);
        return services.stream()
                .map(this::mapToServiceResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(Long businessId, Long serviceId) {
        Service service = serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException(serviceId));
        return mapToServiceResponse(service);
    }

    public ServiceResponse updateService(Long businessId, Long serviceId, ServiceCreateRequest request) {
        Service service = serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException(serviceId));

        if (serviceRepository.existsByBusinessIdAndNameExcludingId(businessId, request.getName(), serviceId)) {
            throw new BadRequestException("Bu isimde bir hizmet zaten mevcut");
        }

        if (request.getCategoryId() != null) {
            categoryRepository.findByIdAndBusinessId(request.getCategoryId(), businessId)
                    .orElseThrow(() -> new ServiceNotFoundException("Kategori bulunamadı"));
        }

        service.setName(request.getName());
        service.setCategoryId(request.getCategoryId());
        service.setDuration(request.getDuration());
        service.setPrice(request.getPrice());

        if (request.getDescription() != null) {
            service.setDescription(request.getDescription());
        }
        if (request.getDisplayOrder() != null) {
            service.setDisplayOrder(request.getDisplayOrder());
        }
        if (request.getIsActive() != null) {
            service.setIsActive(request.getIsActive());
        }

        service = serviceRepository.save(service);
        return mapToServiceResponse(service);
    }

    public void deleteService(Long businessId, Long serviceId) {
        Service service = serviceRepository.findByIdAndBusinessId(serviceId, businessId)
                .orElseThrow(() -> new ServiceNotFoundException(serviceId));

        service.setDeleted(true);
        service.setDeletedAt(LocalDateTime.now());
        serviceRepository.save(service);
    }

    // ==================== Public Methods (for customers) ====================

    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getPublicCategories(Long businessId) {
        return getActiveCategories(businessId);
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getPublicServices(Long businessId) {
        return getActiveServices(businessId);
    }

    // ==================== Helper Methods ====================

    private ServiceCategoryResponse mapToCategoryResponse(ServiceCategory category) {
        int serviceCount = (int) serviceRepository.findByCategoryId(category.getId()).size();

        return ServiceCategoryResponse.builder()
                .id(category.getId())
                .businessId(category.getBusinessId())
                .name(category.getName())
                .description(category.getDescription())
                .displayOrder(category.getDisplayOrder())
                .isActive(category.getIsActive())
                .serviceCount(serviceCount)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    private ServiceResponse mapToServiceResponse(Service service) {
        String categoryName = null;
        if (service.getCategoryId() != null) {
            categoryName = categoryRepository.findByIdAndDeletedFalse(service.getCategoryId())
                    .map(ServiceCategory::getName)
                    .orElse(null);
        }

        return ServiceResponse.builder()
                .id(service.getId())
                .businessId(service.getBusinessId())
                .categoryId(service.getCategoryId())
                .categoryName(categoryName)
                .name(service.getName())
                .description(service.getDescription())
                .duration(service.getDuration())
                .price(service.getPrice())
                .displayOrder(service.getDisplayOrder())
                .isActive(service.getIsActive())
                .createdAt(service.getCreatedAt())
                .updatedAt(service.getUpdatedAt())
                .build();
    }
}
