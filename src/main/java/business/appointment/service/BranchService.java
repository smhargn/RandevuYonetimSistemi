package business.appointment.service;

import business.appointment.dto.request.BranchCreateRequest;
import business.appointment.dto.response.BranchResponse;
import business.appointment.entity.Branch;
import business.appointment.entity.Business;
import business.appointment.exception.BranchNotFoundException;
import business.appointment.exception.BusinessNotFoundException;
import business.appointment.exception.BadRequestException;
import business.appointment.repository.BranchRepository;
import business.appointment.repository.BusinessRepository;
import business.appointment.repository.EmployeeRepository;
import business.appointment.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final BusinessRepository businessRepository;
    private final EmployeeRepository employeeRepository;
    private final ServiceRepository serviceRepository;

    public List<BranchResponse> getBranches(Long businessId) {
        return branchRepository.findByBusinessId(businessId).stream()
                .map(branch -> toResponse(branch, businessId))
                .collect(Collectors.toList());
    }

    public List<BranchResponse> getActiveBranches(Long businessId) {
        return branchRepository.findActiveByBusinessId(businessId).stream()
                .map(branch -> toResponse(branch, businessId))
                .collect(Collectors.toList());
    }

    public BranchResponse getBranchById(Long businessId, Long branchId) {
        Branch branch = branchRepository.findByIdAndBusinessId(branchId, businessId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));
        return toResponse(branch, businessId);
    }

    public BranchResponse getBranchByCode(String branchCode) {
        Branch branch = branchRepository.findByBranchCode(branchCode)
                .orElseThrow(() -> new BranchNotFoundException("Şube bulunamadı"));
        return toResponse(branch, branch.getBusinessId());
    }

    @Transactional
    public BranchResponse createBranch(Long businessId, BranchCreateRequest request) {
        // Validate branch code uniqueness
        if (branchRepository.existsByBusinessIdAndBranchCode(businessId, request.getBranchCode())) {
            throw new BadRequestException("Bu şube kodu zaten kullanımda");
        }

        // Check if this is the first branch
        boolean isFirstBranch = branchRepository.countByBusinessId(businessId) == 0;

        Branch branch = Branch.builder()
                .businessId(businessId)
                .name(request.getName())
                .branchCode(request.getBranchCode())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .description(request.getDescription())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isMain(isFirstBranch || Boolean.TRUE.equals(request.getIsMain()))
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        // If this branch is set as main, remove main from other branches
        if (branch.getIsMain()) {
            setAsMainBranch(businessId, null);
        }

        branch = branchRepository.save(branch);
        return toResponse(branch, businessId);
    }

    @Transactional
    public BranchResponse updateBranch(Long businessId, Long branchId, BranchCreateRequest request) {
        Branch branch = branchRepository.findByIdAndBusinessId(branchId, businessId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));

        // Validate branch code uniqueness if changed
        if (!branch.getBranchCode().equals(request.getBranchCode()) &&
                branchRepository.existsByBusinessIdAndBranchCodeExcludingId(businessId, request.getBranchCode(), branchId)) {
            throw new BadRequestException("Bu şube kodu zaten kullanımda");
        }

        branch.setName(request.getName());
        branch.setBranchCode(request.getBranchCode());
        branch.setAddress(request.getAddress());
        branch.setPhone(request.getPhone());
        branch.setEmail(request.getEmail());
        branch.setDescription(request.getDescription());
        branch.setLatitude(request.getLatitude());
        branch.setLongitude(request.getLongitude());
        if (request.getIsActive() != null) {
            branch.setIsActive(request.getIsActive());
        }
        if (request.getDisplayOrder() != null) {
            branch.setDisplayOrder(request.getDisplayOrder());
        }

        // Handle main branch change
        if (Boolean.TRUE.equals(request.getIsMain()) && !branch.getIsMain()) {
            setAsMainBranch(businessId, branchId);
            branch.setIsMain(true);
        }

        branch = branchRepository.save(branch);
        return toResponse(branch, businessId);
    }

    @Transactional
    public void deleteBranch(Long businessId, Long branchId) {
        Branch branch = branchRepository.findByIdAndBusinessId(branchId, businessId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));

        // Don't allow deleting the main branch if there are other branches
        if (branch.getIsMain() && branchRepository.countByBusinessId(businessId) > 1) {
            throw new BadRequestException("Ana şube silinemez. Lütfen önce başka bir şubeyi ana şube olarak ayarlayın.");
        }

        branch.setDeleted(true);
        branch.setDeletedAt(LocalDateTime.now());
        branchRepository.save(branch);
    }

    @Transactional
    public BranchResponse setAsMain(Long businessId, Long branchId) {
        Branch branch = branchRepository.findByIdAndBusinessId(branchId, businessId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));

        setAsMainBranch(businessId, branchId);
        branch.setIsMain(true);
        branch = branchRepository.save(branch);

        return toResponse(branch, businessId);
    }

    /**
     * Get or create main branch for a business.
     * Called when business needs a default branch.
     */
    @Transactional
    public Branch getOrCreateMainBranch(Long businessId) {
        return branchRepository.findMainBranchByBusinessId(businessId)
                .orElseGet(() -> {
                    Business business = businessRepository.findById(businessId)
                            .orElseThrow(() -> new BusinessNotFoundException("İşletme bulunamadı"));

                    Branch mainBranch = Branch.builder()
                            .businessId(businessId)
                            .name("Ana Şube")
                            .branchCode(business.getBusinessCode() + "-MAIN")
                            .address(business.getAddress())
                            .phone(business.getPhone())
                            .email(business.getEmail())
                            .isMain(true)
                            .isActive(true)
                            .displayOrder(0)
                            .build();

                    return branchRepository.save(mainBranch);
                });
    }

    private void setAsMainBranch(Long businessId, Long newMainBranchId) {
        branchRepository.findMainBranchByBusinessId(businessId)
                .filter(b -> !b.getId().equals(newMainBranchId))
                .ifPresent(oldMain -> {
                    oldMain.setIsMain(false);
                    branchRepository.save(oldMain);
                });
    }

    private BranchResponse toResponse(Branch branch, Long businessId) {
        // Count employees and services for this branch
        Integer employeeCount = countEmployeesInBranch(businessId, branch.getId());
        Integer serviceCount = countServicesInBranch(businessId, branch.getId());

        return BranchResponse.builder()
                .id(branch.getId())
                .businessId(branch.getBusinessId())
                .name(branch.getName())
                .branchCode(branch.getBranchCode())
                .address(branch.getAddress())
                .phone(branch.getPhone())
                .email(branch.getEmail())
                .description(branch.getDescription())
                .latitude(branch.getLatitude())
                .longitude(branch.getLongitude())
                .isMain(branch.getIsMain())
                .isActive(branch.getIsActive())
                .displayOrder(branch.getDisplayOrder())
                .createdAt(branch.getCreatedAt())
                .employeeCount(employeeCount)
                .serviceCount(serviceCount)
                .build();
    }

    private Integer countEmployeesInBranch(Long businessId, Long branchId) {
        // This would need a repository method - for now return 0
        // In production, add: employeeRepository.countByBusinessIdAndBranchId(businessId, branchId)
        return 0;
    }

    private Integer countServicesInBranch(Long businessId, Long branchId) {
        // This would need a repository method - for now return 0
        // In production, add: serviceRepository.countByBusinessIdAndBranchId(businessId, branchId)
        return 0;
    }
}
