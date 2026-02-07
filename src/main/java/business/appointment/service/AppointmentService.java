package business.appointment.service;

import business.appointment.dto.request.AppointmentBookRequest;
import business.appointment.dto.response.AppointmentResponse;
import business.appointment.entity.Appointment;
import business.appointment.entity.Business;
import business.appointment.entity.TimeSlot;
import business.appointment.entity.User;
import business.appointment.exception.BusinessNotFoundException;
import business.appointment.exception.SlotNotAvailableException;
import business.appointment.exception.TimeSlotNotFoundException;
import business.appointment.exception.UnauthorizedAccessException;
import business.appointment.exception.UserNotFoundException;
import business.appointment.repository.AppointmentRepository;
import business.appointment.repository.BusinessRepository;
import business.appointment.repository.TimeSlotRepository;
import business.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final TimeSlotRepository timeSlotRepository;

    public AppointmentResponse bookAppointment(Long userId, AppointmentBookRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı"));

        Business business = businessRepository.findByBusinessCode(request.getBusinessCode())
                .orElseThrow(() -> new BusinessNotFoundException(request.getBusinessCode(), true));

        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new TimeSlotNotFoundException(request.getTimeSlotId()));

        if (!timeSlot.getBusinessId().equals(business.getId())) {
            throw new IllegalArgumentException("Zaman dilimi belirtilen işletmeye ait değil");
        }

        if (!timeSlot.getIsActive()) {
            throw new SlotNotAvailableException("Bu zaman dilimi artık müsait değil");
        }

        int bookedCount = appointmentRepository.countActiveAppointmentsByTimeSlotId(timeSlot.getId());
        if (bookedCount >= timeSlot.getCapacity()) {
            throw new SlotNotAvailableException("Bu zaman dilimi dolu");
        }

        if (appointmentRepository.existsByUserIdAndTimeSlotIdAndStatusNot(
                userId, timeSlot.getId(), Appointment.AppointmentStatus.CANCELLED)) {
            throw new SlotNotAvailableException("Bu zaman dilimi için zaten aktif bir randevunuz var");
        }

        Appointment appointment = Appointment.builder()
                .businessId(business.getId())
                .userId(userId)
                .timeSlotId(timeSlot.getId())
                .status(Appointment.AppointmentStatus.PENDING)
                .notes(request.getNotes())
                .build();

        appointment = appointmentRepository.save(appointment);
        return mapToResponse(appointment, user, business, timeSlot);
    }

    public Page<AppointmentResponse> getUserAppointments(Long userId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByUserId(userId, pageable);
        return appointments.map(appointment -> {
            User user = userRepository.findById(appointment.getUserId()).orElse(null);
            Business business = businessRepository.findById(appointment.getBusinessId()).orElse(null);
            TimeSlot timeSlot = timeSlotRepository.findById(appointment.getTimeSlotId()).orElse(null);
            return mapToResponse(appointment, user, business, timeSlot);
        });
    }

    public Page<AppointmentResponse> getBusinessAppointments(Long businessId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByBusinessId(businessId, pageable);
        return appointments.map(appointment -> {
            User user = userRepository.findById(appointment.getUserId()).orElse(null);
            Business business = businessRepository.findById(appointment.getBusinessId()).orElse(null);
            TimeSlot timeSlot = timeSlotRepository.findById(appointment.getTimeSlotId()).orElse(null);
            return mapToResponse(appointment, user, business, timeSlot);
        });
    }

    public AppointmentResponse updateAppointmentStatus(Long businessId, Long appointmentId, Appointment.AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new TimeSlotNotFoundException("Randevu bulunamadı"));

        if (!appointment.getBusinessId().equals(businessId)) {
            throw new UnauthorizedAccessException("Randevu", "güncelleme");
        }

        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);

        User user = userRepository.findById(appointment.getUserId()).orElse(null);
        Business business = businessRepository.findById(appointment.getBusinessId()).orElse(null);
        TimeSlot timeSlot = timeSlotRepository.findById(appointment.getTimeSlotId()).orElse(null);
        return mapToResponse(appointment, user, business, timeSlot);
    }

    public void cancelAppointment(Long userId, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new TimeSlotNotFoundException("Randevu bulunamadı"));

        if (!appointment.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("Sadece kendi randevularinizi iptal edebilirsiniz");
        }

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointment.setDeleted(true);
        appointment.setDeletedAt(java.time.LocalDateTime.now());
        appointmentRepository.save(appointment);
    }

    private AppointmentResponse mapToResponse(Appointment appointment, User user, Business business, TimeSlot timeSlot) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .businessId(appointment.getBusinessId())
                .businessName(business != null ? business.getName() : null)
                .userId(appointment.getUserId())
                .userName(user != null ? user.getName() : null)
                .userPhoneNumber(user != null ? user.getPhoneNumber() : null)
                .timeSlotId(appointment.getTimeSlotId())
                .slotDate(timeSlot != null ? timeSlot.getDate() : null)
                .slotStartTime(timeSlot != null ? timeSlot.getStartTime().toString() : null)
                .slotEndTime(timeSlot != null ? timeSlot.getEndTime().toString() : null)
                .status(appointment.getStatus())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
}
