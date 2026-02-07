package business.appointment.service;

import business.appointment.dto.request.TimeSlotCreateRequest;
import business.appointment.dto.response.TimeSlotResponse;
import business.appointment.entity.Business;
import business.appointment.entity.TimeSlot;
import business.appointment.exception.BusinessNotFoundException;
import business.appointment.exception.TimeSlotNotFoundException;
import business.appointment.exception.UnauthorizedAccessException;
import business.appointment.repository.BusinessRepository;
import business.appointment.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final BusinessRepository businessRepository;

    public TimeSlotResponse createTimeSlot(Long businessId, TimeSlotCreateRequest request) {
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new IllegalArgumentException("Başlangıç saati bitiş saatinden önce olmalıdır");
        }

        TimeSlot timeSlot = TimeSlot.builder()
                .businessId(businessId)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .capacity(request.getCapacity())
                .isActive(true)
                .build();

        timeSlot = timeSlotRepository.save(timeSlot);
        return mapToResponse(timeSlot, 0);
    }

    public List<TimeSlotResponse> getBusinessSlots(Long businessId) {
        List<TimeSlot> slots = timeSlotRepository.findByBusinessIdAndIsActiveTrueOrderByDateAscStartTimeAsc(businessId);
        return slots.stream()
                .map(slot -> {
                    int bookedCount = timeSlotRepository.countBookedAppointmentsByTimeSlotId(slot.getId());
                    return mapToResponse(slot, bookedCount);
                })
                .collect(Collectors.toList());
    }

    public List<TimeSlotResponse> getAvailableSlotsByBusinessCode(String businessCode) {
        List<TimeSlot> slots = timeSlotRepository.findByBusinessIdAndIsActiveTrueOrderByDateAscStartTimeAsc(
                getBusinessIdFromCode(businessCode)
        );
        return slots.stream()
                .map(slot -> {
                    int bookedCount = timeSlotRepository.countBookedAppointmentsByTimeSlotId(slot.getId());
                    return mapToResponse(slot, bookedCount);
                })
                .filter(slot -> slot.getAvailableSlots() > 0)
                .collect(Collectors.toList());
    }

    public List<TimeSlotResponse> getAvailableSlotsByDate(String businessCode, LocalDate date) {
        List<TimeSlot> slots = timeSlotRepository.findByBusinessIdAndDateAndIsActiveTrue(
                getBusinessIdFromCode(businessCode),
                date
        );
        return slots.stream()
                .map(slot -> {
                    int bookedCount = timeSlotRepository.countBookedAppointmentsByTimeSlotId(slot.getId());
                    return mapToResponse(slot, bookedCount);
                })
                .filter(slot -> slot.getAvailableSlots() > 0)
                .collect(Collectors.toList());
    }

    public TimeSlotResponse updateTimeSlot(Long businessId, Long slotId, TimeSlotCreateRequest request) {
        TimeSlot timeSlot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new TimeSlotNotFoundException(slotId));

        if (!timeSlot.getBusinessId().equals(businessId)) {
            throw new UnauthorizedAccessException("Zaman dilimi", "güncelleme");
        }

        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new IllegalArgumentException("Başlangıç saati bitiş saatinden önce olmalıdır");
        }

        timeSlot.setDate(request.getDate());
        timeSlot.setStartTime(request.getStartTime());
        timeSlot.setEndTime(request.getEndTime());
        timeSlot.setCapacity(request.getCapacity());

        timeSlot = timeSlotRepository.save(timeSlot);
        int bookedCount = timeSlotRepository.countBookedAppointmentsByTimeSlotId(slotId);
        return mapToResponse(timeSlot, bookedCount);
    }

    public void deleteTimeSlot(Long businessId, Long slotId) {
        TimeSlot timeSlot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new TimeSlotNotFoundException(slotId));

        if (!timeSlot.getBusinessId().equals(businessId)) {
            throw new UnauthorizedAccessException("Zaman dilimi", "silme");
        }

        timeSlot.setDeleted(true);
        timeSlot.setDeletedAt(java.time.LocalDateTime.now());
        timeSlotRepository.save(timeSlot);
    }

    private Long getBusinessIdFromCode(String businessCode) {
        Business business = businessRepository.findByBusinessCode(businessCode)
                .orElseThrow(() -> new BusinessNotFoundException(businessCode, true));
        return business.getId();
    }

    private TimeSlotResponse mapToResponse(TimeSlot timeSlot, int bookedCount) {
        return TimeSlotResponse.builder()
                .id(timeSlot.getId())
                .businessId(timeSlot.getBusinessId())
                .date(timeSlot.getDate())
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .capacity(timeSlot.getCapacity())
                .bookedCount(bookedCount)
                .availableSlots(timeSlot.getCapacity() - bookedCount)
                .isActive(timeSlot.getIsActive())
                .createdAt(timeSlot.getCreatedAt())
                .build();
    }
}
