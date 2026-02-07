package business.appointment.service;

import business.appointment.dto.request.CustomerNoteRequest;
import business.appointment.dto.request.CustomerTagRequest;
import business.appointment.dto.request.CustomerUpdateRequest;
import business.appointment.dto.response.AppointmentResponse;
import business.appointment.dto.response.CustomerDetailResponse;
import business.appointment.dto.response.CustomerNoteResponse;
import business.appointment.dto.response.CustomerTagResponse;
import business.appointment.entity.*;
import business.appointment.repository.*;
import business.appointment.exception.UserNotFoundException;
import business.appointment.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final CustomerNoteRepository customerNoteRepository;
    private final CustomerTagRepository customerTagRepository;
    private final CustomerTagMappingRepository customerTagMappingRepository;

    // ===== Customer List & Details =====

    public Page<CustomerDetailResponse> getCustomers(Long businessId, Pageable pageable) {
        List<Long> customerIds = appointmentRepository.findDistinctUserIdsByBusinessId(businessId);

        if (customerIds.isEmpty()) {
            return Page.empty(pageable);
        }

        List<User> customers = userRepository.findByIdInAndDeletedFalse(customerIds);

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), customers.size());

        if (start > customers.size()) {
            return Page.empty(pageable);
        }

        List<CustomerDetailResponse> content = customers.subList(start, end).stream()
                .map(user -> buildCustomerDetail(user, businessId, false))
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, customers.size());
    }

    public CustomerDetailResponse getCustomerDetail(Long businessId, Long userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UserNotFoundException("Müşteri bulunamadı"));

        return buildCustomerDetail(user, businessId, true);
    }

    public Page<AppointmentResponse> getCustomerAppointments(Long businessId, Long userId, Pageable pageable) {
        return appointmentRepository.findByBusinessIdAndUserId(businessId, userId, pageable)
                .map(this::toAppointmentResponse);
    }

    @Transactional
    public CustomerDetailResponse updateCustomer(Long businessId, Long userId, CustomerUpdateRequest request) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new UserNotFoundException("Müşteri bulunamadı"));

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (request.getPreferredContactMethod() != null) {
            user.setPreferredContactMethod(request.getPreferredContactMethod());
        }

        userRepository.save(user);
        return buildCustomerDetail(user, businessId, true);
    }

    // ===== Customer Notes =====

    public List<CustomerNoteResponse> getCustomerNotes(Long businessId, Long userId) {
        return customerNoteRepository.findByBusinessIdAndUserIdAndDeletedFalseOrderByCreatedAtDesc(businessId, userId)
                .stream()
                .map(this::toNoteResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerNoteResponse createNote(Long businessId, Long userId, CustomerNoteRequest request, String createdBy) {
        CustomerNote note = CustomerNote.builder()
                .businessId(businessId)
                .userId(userId)
                .content(request.getContent())
                .createdBy(createdBy)
                .build();

        note = customerNoteRepository.save(note);
        return toNoteResponse(note);
    }

    @Transactional
    public CustomerNoteResponse updateNote(Long businessId, Long noteId, CustomerNoteRequest request) {
        CustomerNote note = customerNoteRepository.findById(noteId)
                .filter(n -> n.getBusinessId().equals(businessId) && !n.getDeleted())
                .orElseThrow(() -> new UserNotFoundException("Not bulunamadı"));

        note.setContent(request.getContent());
        note = customerNoteRepository.save(note);
        return toNoteResponse(note);
    }

    @Transactional
    public void deleteNote(Long businessId, Long noteId) {
        CustomerNote note = customerNoteRepository.findById(noteId)
                .filter(n -> n.getBusinessId().equals(businessId) && !n.getDeleted())
                .orElseThrow(() -> new UserNotFoundException("Not bulunamadı"));

        note.setDeleted(true);
        note.setDeletedAt(LocalDateTime.now());
        customerNoteRepository.save(note);
    }

    // ===== Customer Tags =====

    public List<CustomerTagResponse> getTags(Long businessId) {
        return customerTagRepository.findByBusinessIdAndDeletedFalseOrderByNameAsc(businessId)
                .stream()
                .map(this::toTagResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerTagResponse createTag(Long businessId, CustomerTagRequest request) {
        if (customerTagRepository.existsByBusinessIdAndNameAndDeletedFalse(businessId, request.getName())) {
            throw new BadRequestException("Bu isimde bir etiket zaten mevcut");
        }

        CustomerTag tag = CustomerTag.builder()
                .businessId(businessId)
                .name(request.getName())
                .color(request.getColor() != null ? request.getColor() : "#6B7280")
                .description(request.getDescription())
                .build();

        tag = customerTagRepository.save(tag);
        return toTagResponse(tag);
    }

    @Transactional
    public CustomerTagResponse updateTag(Long businessId, Long tagId, CustomerTagRequest request) {
        CustomerTag tag = customerTagRepository.findByBusinessIdAndIdAndDeletedFalse(businessId, tagId)
                .orElseThrow(() -> new UserNotFoundException("Etiket bulunamadı"));

        if (!tag.getName().equals(request.getName()) &&
                customerTagRepository.existsByBusinessIdAndNameAndDeletedFalse(businessId, request.getName())) {
            throw new BadRequestException("Bu isimde bir etiket zaten mevcut");
        }

        tag.setName(request.getName());
        if (request.getColor() != null) {
            tag.setColor(request.getColor());
        }
        tag.setDescription(request.getDescription());

        tag = customerTagRepository.save(tag);
        return toTagResponse(tag);
    }

    @Transactional
    public void deleteTag(Long businessId, Long tagId) {
        CustomerTag tag = customerTagRepository.findByBusinessIdAndIdAndDeletedFalse(businessId, tagId)
                .orElseThrow(() -> new UserNotFoundException("Etiket bulunamadı"));

        tag.setDeleted(true);
        tag.setDeletedAt(LocalDateTime.now());
        customerTagRepository.save(tag);
    }

    // ===== Customer Tag Assignments =====

    public List<CustomerTagResponse> getCustomerTags(Long businessId, Long userId) {
        List<CustomerTagMapping> mappings = customerTagMappingRepository.findByBusinessIdAndUserId(businessId, userId);
        List<Long> tagIds = mappings.stream().map(CustomerTagMapping::getTagId).collect(Collectors.toList());

        return customerTagRepository.findAllById(tagIds).stream()
                .filter(t -> !t.getDeleted())
                .map(this::toTagResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void assignTagToCustomer(Long businessId, Long userId, Long tagId) {
        // Verify tag exists
        customerTagRepository.findByBusinessIdAndIdAndDeletedFalse(businessId, tagId)
                .orElseThrow(() -> new UserNotFoundException("Etiket bulunamadı"));

        // Check if already assigned
        if (customerTagMappingRepository.findByBusinessIdAndUserIdAndTagId(businessId, userId, tagId).isPresent()) {
            return; // Already assigned
        }

        CustomerTagMapping mapping = CustomerTagMapping.builder()
                .businessId(businessId)
                .userId(userId)
                .tagId(tagId)
                .build();

        customerTagMappingRepository.save(mapping);
    }

    @Transactional
    public void removeTagFromCustomer(Long businessId, Long userId, Long tagId) {
        customerTagMappingRepository.findByBusinessIdAndUserIdAndTagId(businessId, userId, tagId)
                .ifPresent(customerTagMappingRepository::delete);
    }

    // ===== Birthday Customers =====

    public List<CustomerDetailResponse> getCustomersByBirthdayMonth(Long businessId, int month) {
        List<Long> customerIds = appointmentRepository.findDistinctUserIdsByBusinessId(businessId);

        if (customerIds.isEmpty()) {
            return List.of();
        }

        return userRepository.findByIdInAndBirthdayMonth(customerIds, month).stream()
                .map(user -> buildCustomerDetail(user, businessId, false))
                .collect(Collectors.toList());
    }

    // ===== Helper Methods =====

    private CustomerDetailResponse buildCustomerDetail(User user, Long businessId, boolean includeDetails) {
        Integer totalAppointments = appointmentRepository.countByBusinessIdAndUserId(businessId, user.getId());
        Integer completedAppointments = appointmentRepository.countByBusinessIdAndUserIdAndStatus(
                businessId, user.getId(), Appointment.AppointmentStatus.CONFIRMED);
        Integer cancelledAppointments = appointmentRepository.countByBusinessIdAndUserIdAndStatus(
                businessId, user.getId(), Appointment.AppointmentStatus.CANCELLED);

        LocalDateTime lastVisit = null;
        List<Appointment> lastAppointments = appointmentRepository.findLastCompletedByBusinessIdAndUserId(
                businessId, user.getId(), PageRequest.of(0, 1));
        if (!lastAppointments.isEmpty()) {
            lastVisit = lastAppointments.get(0).getCreatedAt();
        }

        CustomerDetailResponse.CustomerDetailResponseBuilder builder = CustomerDetailResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .birthday(user.getBirthday())
                .preferredContactMethod(user.getPreferredContactMethod())
                .createdAt(user.getCreatedAt())
                .totalAppointments(totalAppointments)
                .completedAppointments(completedAppointments)
                .cancelledAppointments(cancelledAppointments)
                .lastVisit(lastVisit);

        if (includeDetails) {
            List<CustomerTagResponse> tags = getCustomerTags(businessId, user.getId());
            List<CustomerNoteResponse> notes = customerNoteRepository
                    .findByBusinessIdAndUserIdAndDeletedFalseOrderByCreatedAtDesc(businessId, user.getId())
                    .stream()
                    .limit(5)
                    .map(this::toNoteResponse)
                    .collect(Collectors.toList());

            builder.tags(tags).recentNotes(notes);
        }

        return builder.build();
    }

    private CustomerNoteResponse toNoteResponse(CustomerNote note) {
        return CustomerNoteResponse.builder()
                .id(note.getId())
                .userId(note.getUserId())
                .content(note.getContent())
                .createdBy(note.getCreatedBy())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }

    private CustomerTagResponse toTagResponse(CustomerTag tag) {
        return CustomerTagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .color(tag.getColor())
                .description(tag.getDescription())
                .createdAt(tag.getCreatedAt())
                .build();
    }

    private AppointmentResponse toAppointmentResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .userId(appointment.getUserId())
                .businessId(appointment.getBusinessId())
                .timeSlotId(appointment.getTimeSlotId())
                .status(appointment.getStatus())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}
