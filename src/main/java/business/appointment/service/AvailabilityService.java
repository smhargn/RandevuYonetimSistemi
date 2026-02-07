package business.appointment.service;

import business.appointment.dto.request.HolidayRequest;
import business.appointment.dto.request.TimeSlotOverrideRequest;
import business.appointment.dto.request.WorkingHoursRequest;
import business.appointment.dto.response.*;
import business.appointment.entity.*;
import business.appointment.repository.*;
import business.appointment.exception.BadRequestException;
import business.appointment.exception.EmployeeNotFoundException;
import business.appointment.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityService {

    private final WorkingHoursTemplateRepository workingHoursRepository;
    private final BreakTimeRepository breakTimeRepository;
    private final HolidayRepository holidayRepository;
    private final TimeSlotOverrideRepository overrideRepository;
    private final EmployeeRepository employeeRepository;
    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;

    // ==================== Working Hours ====================

    public List<WorkingHoursResponse> getBusinessWorkingHours(Long businessId) {
        List<WorkingHoursTemplate> templates = workingHoursRepository.findBusinessWorkingHours(businessId);

        // If no templates exist, create default ones
        if (templates.isEmpty()) {
            templates = createDefaultWorkingHours(businessId, null);
        }

        return templates.stream()
                .map(this::mapToWorkingHoursResponse)
                .collect(Collectors.toList());
    }

    public List<WorkingHoursResponse> getEmployeeWorkingHours(Long businessId, Long employeeId) {
        employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        List<WorkingHoursTemplate> templates = workingHoursRepository.findEmployeeWorkingHours(businessId, employeeId);
        return templates.stream()
                .map(this::mapToWorkingHoursResponse)
                .collect(Collectors.toList());
    }

    public WorkingHoursResponse updateWorkingHours(Long businessId, WorkingHoursRequest request) {
        DayOfWeek dayOfWeek = request.getDayOfWeek();
        Long employeeId = request.getEmployeeId();

        WorkingHoursTemplate template;
        if (employeeId != null) {
            template = workingHoursRepository.findEmployeeWorkingHoursByDay(businessId, employeeId, dayOfWeek)
                    .orElseGet(() -> WorkingHoursTemplate.builder()
                            .businessId(businessId)
                            .employeeId(employeeId)
                            .dayOfWeek(dayOfWeek)
                            .build());
        } else {
            template = workingHoursRepository.findBusinessWorkingHoursByDay(businessId, dayOfWeek)
                    .orElseGet(() -> WorkingHoursTemplate.builder()
                            .businessId(businessId)
                            .dayOfWeek(dayOfWeek)
                            .build());
        }

        template.setIsWorkingDay(request.getIsWorkingDay() != null ? request.getIsWorkingDay() : true);
        template.setStartTime(request.getStartTime());
        template.setEndTime(request.getEndTime());

        template = workingHoursRepository.save(template);

        // Update breaks
        if (request.getBreaks() != null) {
            breakTimeRepository.deleteByWorkingHoursId(template.getId());
            for (WorkingHoursRequest.BreakTimeRequest breakReq : request.getBreaks()) {
                BreakTime breakTime = BreakTime.builder()
                        .workingHoursId(template.getId())
                        .name(breakReq.getName())
                        .startTime(breakReq.getStartTime())
                        .endTime(breakReq.getEndTime())
                        .build();
                breakTimeRepository.save(breakTime);
            }
        }

        return mapToWorkingHoursResponse(template);
    }

    public List<WorkingHoursResponse> updateAllWorkingHours(Long businessId, List<WorkingHoursRequest> requests) {
        List<WorkingHoursResponse> results = new ArrayList<>();
        for (WorkingHoursRequest request : requests) {
            results.add(updateWorkingHours(businessId, request));
        }
        return results;
    }

    // ==================== Holidays ====================

    public List<HolidayResponse> getHolidays(Long businessId) {
        List<Holiday> holidays = holidayRepository.findBusinessHolidays(businessId);
        return holidays.stream()
                .map(this::mapToHolidayResponse)
                .collect(Collectors.toList());
    }

    public HolidayResponse createHoliday(Long businessId, HolidayRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Bitiş tarihi başlangıç tarihinden önce olamaz");
        }

        Holiday holiday = Holiday.builder()
                .businessId(businessId)
                .employeeId(request.getEmployeeId())
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isRecurring(request.getIsRecurring() != null ? request.getIsRecurring() : false)
                .description(request.getDescription())
                .build();

        holiday = holidayRepository.save(holiday);
        return mapToHolidayResponse(holiday);
    }

    public HolidayResponse updateHoliday(Long businessId, Long holidayId, HolidayRequest request) {
        Holiday holiday = holidayRepository.findByIdAndBusinessId(holidayId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Tatil günü bulunamadı"));

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Bitiş tarihi başlangıç tarihinden önce olamaz");
        }

        holiday.setName(request.getName());
        holiday.setStartDate(request.getStartDate());
        holiday.setEndDate(request.getEndDate());
        holiday.setIsRecurring(request.getIsRecurring() != null ? request.getIsRecurring() : false);
        holiday.setDescription(request.getDescription());

        holiday = holidayRepository.save(holiday);
        return mapToHolidayResponse(holiday);
    }

    public void deleteHoliday(Long businessId, Long holidayId) {
        Holiday holiday = holidayRepository.findByIdAndBusinessId(holidayId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Tatil günü bulunamadı"));

        holiday.setDeleted(true);
        holiday.setDeletedAt(LocalDateTime.now());
        holidayRepository.save(holiday);
    }

    // ==================== Time Slot Overrides ====================

    public List<TimeSlotOverrideResponse> getOverrides(Long businessId, LocalDate startDate, LocalDate endDate) {
        List<TimeSlotOverride> overrides = overrideRepository.findBusinessOverridesInRange(businessId, startDate, endDate);
        return overrides.stream()
                .map(this::mapToOverrideResponse)
                .collect(Collectors.toList());
    }

    public TimeSlotOverrideResponse createOverride(Long businessId, TimeSlotOverrideRequest request) {
        // Check if override already exists for this date
        Optional<TimeSlotOverride> existing = request.getEmployeeId() != null
                ? overrideRepository.findEmployeeOverrideByDate(businessId, request.getEmployeeId(), request.getOverrideDate())
                : overrideRepository.findBusinessOverrideByDate(businessId, request.getOverrideDate());

        TimeSlotOverride override;
        if (existing.isPresent()) {
            override = existing.get();
        } else {
            override = TimeSlotOverride.builder()
                    .businessId(businessId)
                    .employeeId(request.getEmployeeId())
                    .build();
        }

        override.setOverrideDate(request.getOverrideDate());
        override.setOverrideType(request.getOverrideType());
        override.setStartTime(request.getStartTime());
        override.setEndTime(request.getEndTime());
        override.setReason(request.getReason());

        override = overrideRepository.save(override);
        return mapToOverrideResponse(override);
    }

    public void deleteOverride(Long businessId, Long overrideId) {
        TimeSlotOverride override = overrideRepository.findByIdAndBusinessId(overrideId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Zaman ayarı bulunamadı"));

        override.setDeleted(true);
        override.setDeletedAt(LocalDateTime.now());
        overrideRepository.save(override);
    }

    // ==================== Calendar View ====================

    @Transactional(readOnly = true)
    public List<CalendarDayResponse> getCalendar(Long businessId, LocalDate startDate, LocalDate endDate) {
        List<CalendarDayResponse> calendar = new ArrayList<>();

        List<Holiday> holidays = holidayRepository.findBusinessHolidaysInRange(businessId, startDate, endDate);
        List<TimeSlotOverride> overrides = overrideRepository.findBusinessOverridesInRange(businessId, startDate, endDate);
        List<WorkingHoursTemplate> workingHours = workingHoursRepository.findBusinessWorkingHours(businessId);

        Map<DayOfWeek, WorkingHoursTemplate> workingHoursMap = workingHours.stream()
                .collect(Collectors.toMap(WorkingHoursTemplate::getDayOfWeek, w -> w, (a, b) -> a));

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            CalendarDayResponse dayResponse = buildCalendarDay(businessId, date, holidays, overrides, workingHoursMap);
            calendar.add(dayResponse);
        }

        return calendar;
    }

    // ==================== Availability Check ====================

    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long businessId, LocalDate date, Long serviceId) {
        // Check if it's a holiday
        boolean isHoliday = holidayRepository.isBusinessHoliday(businessId, date);
        String holidayName = null;
        if (isHoliday) {
            Holiday holiday = holidayRepository.findBusinessHolidaysInRange(businessId, date, date)
                    .stream().findFirst().orElse(null);
            if (holiday != null) {
                holidayName = holiday.getName();
            }
        }

        // Check for override
        Optional<TimeSlotOverride> override = overrideRepository.findBusinessOverrideByDate(businessId, date);
        if (override.isPresent() && override.get().getOverrideType() == TimeSlotOverride.OverrideType.CLOSED) {
            return AvailabilityResponse.builder()
                    .date(date)
                    .isAvailable(false)
                    .isHoliday(isHoliday)
                    .holidayName(override.get().getReason())
                    .availableSlots(Collections.emptyList())
                    .build();
        }

        if (isHoliday) {
            return AvailabilityResponse.builder()
                    .date(date)
                    .isAvailable(false)
                    .isHoliday(true)
                    .holidayName(holidayName)
                    .availableSlots(Collections.emptyList())
                    .build();
        }

        // Get working hours for this day
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        Optional<WorkingHoursTemplate> workingHoursOpt = workingHoursRepository.findBusinessWorkingHoursByDay(businessId, dayOfWeek);

        if (workingHoursOpt.isEmpty() || !workingHoursOpt.get().getIsWorkingDay()) {
            return AvailabilityResponse.builder()
                    .date(date)
                    .isAvailable(false)
                    .isHoliday(false)
                    .availableSlots(Collections.emptyList())
                    .build();
        }

        WorkingHoursTemplate workingHours = workingHoursOpt.get();
        LocalTime startTime = override.map(TimeSlotOverride::getStartTime).orElse(workingHours.getStartTime());
        LocalTime endTime = override.map(TimeSlotOverride::getEndTime).orElse(workingHours.getEndTime());

        // Generate time slots (assuming 30 minute intervals)
        List<AvailabilityResponse.TimeSlotAvailability> slots = generateTimeSlots(businessId, date, startTime, endTime);

        return AvailabilityResponse.builder()
                .date(date)
                .isAvailable(!slots.isEmpty())
                .isHoliday(false)
                .availableSlots(slots)
                .build();
    }

    // ==================== Helper Methods ====================

    private List<WorkingHoursTemplate> createDefaultWorkingHours(Long businessId, Long employeeId) {
        List<WorkingHoursTemplate> templates = new ArrayList<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            boolean isWorkingDay = day != DayOfWeek.SUNDAY;
            WorkingHoursTemplate template = WorkingHoursTemplate.builder()
                    .businessId(businessId)
                    .employeeId(employeeId)
                    .dayOfWeek(day)
                    .isWorkingDay(isWorkingDay)
                    .startTime(isWorkingDay ? LocalTime.of(9, 0) : null)
                    .endTime(isWorkingDay ? LocalTime.of(18, 0) : null)
                    .build();
            templates.add(workingHoursRepository.save(template));
        }

        return templates;
    }

    private List<AvailabilityResponse.TimeSlotAvailability> generateTimeSlots(Long businessId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<AvailabilityResponse.TimeSlotAvailability> slots = new ArrayList<>();
        int slotDuration = 30; // minutes

        LocalTime current = startTime;
        while (current.plusMinutes(slotDuration).isBefore(endTime) || current.plusMinutes(slotDuration).equals(endTime)) {
            LocalTime slotEnd = current.plusMinutes(slotDuration);

            slots.add(AvailabilityResponse.TimeSlotAvailability.builder()
                    .startTime(current)
                    .endTime(slotEnd)
                    .isAvailable(true)
                    .capacity(1)
                    .bookedCount(0)
                    .build());

            current = slotEnd;
        }

        return slots;
    }

    private CalendarDayResponse buildCalendarDay(Long businessId, LocalDate date, List<Holiday> holidays,
                                                  List<TimeSlotOverride> overrides, Map<DayOfWeek, WorkingHoursTemplate> workingHoursMap) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        WorkingHoursTemplate workingHours = workingHoursMap.get(dayOfWeek);

        // Check holiday
        Holiday holiday = holidays.stream()
                .filter(h -> !date.isBefore(h.getStartDate()) && !date.isAfter(h.getEndDate()))
                .findFirst()
                .orElse(null);

        // Check override
        TimeSlotOverride override = overrides.stream()
                .filter(o -> o.getOverrideDate().equals(date))
                .findFirst()
                .orElse(null);

        boolean isWorkingDay = workingHours != null && workingHours.getIsWorkingDay();
        boolean isHoliday = holiday != null;
        boolean hasOverride = override != null;

        if (hasOverride && override.getOverrideType() == TimeSlotOverride.OverrideType.CLOSED) {
            isWorkingDay = false;
        }

        LocalTime startTime = null;
        LocalTime endTime = null;

        if (isWorkingDay && !isHoliday) {
            if (hasOverride && override.getStartTime() != null) {
                startTime = override.getStartTime();
                endTime = override.getEndTime();
            } else if (workingHours != null) {
                startTime = workingHours.getStartTime();
                endTime = workingHours.getEndTime();
            }
        }

        return CalendarDayResponse.builder()
                .date(date)
                .dayOfWeek(dayOfWeek.getDisplayName(TextStyle.FULL, new Locale("tr")))
                .isWorkingDay(isWorkingDay && !isHoliday)
                .isHoliday(isHoliday)
                .holidayName(isHoliday ? holiday.getName() : null)
                .hasOverride(hasOverride)
                .workingStartTime(startTime)
                .workingEndTime(endTime)
                .totalAppointments(0)
                .pendingAppointments(0)
                .confirmedAppointments(0)
                .appointments(Collections.emptyList())
                .build();
    }

    private WorkingHoursResponse mapToWorkingHoursResponse(WorkingHoursTemplate template) {
        List<BreakTime> breaks = breakTimeRepository.findByWorkingHoursId(template.getId());

        List<WorkingHoursResponse.BreakTimeResponse> breakResponses = breaks.stream()
                .map(b -> WorkingHoursResponse.BreakTimeResponse.builder()
                        .id(b.getId())
                        .name(b.getName())
                        .startTime(b.getStartTime())
                        .endTime(b.getEndTime())
                        .build())
                .collect(Collectors.toList());

        String dayName = template.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("tr"));

        return WorkingHoursResponse.builder()
                .id(template.getId())
                .businessId(template.getBusinessId())
                .employeeId(template.getEmployeeId())
                .dayOfWeek(template.getDayOfWeek())
                .dayName(dayName)
                .isWorkingDay(template.getIsWorkingDay())
                .startTime(template.getStartTime())
                .endTime(template.getEndTime())
                .breaks(breakResponses)
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }

    private HolidayResponse mapToHolidayResponse(Holiday holiday) {
        String employeeName = null;
        if (holiday.getEmployeeId() != null) {
            employeeName = employeeRepository.findByIdAndDeletedFalse(holiday.getEmployeeId())
                    .map(Employee::getName)
                    .orElse(null);
        }

        int totalDays = (int) ChronoUnit.DAYS.between(holiday.getStartDate(), holiday.getEndDate()) + 1;

        return HolidayResponse.builder()
                .id(holiday.getId())
                .businessId(holiday.getBusinessId())
                .employeeId(holiday.getEmployeeId())
                .employeeName(employeeName)
                .name(holiday.getName())
                .startDate(holiday.getStartDate())
                .endDate(holiday.getEndDate())
                .isRecurring(holiday.getIsRecurring())
                .description(holiday.getDescription())
                .totalDays(totalDays)
                .createdAt(holiday.getCreatedAt())
                .updatedAt(holiday.getUpdatedAt())
                .build();
    }

    private TimeSlotOverrideResponse mapToOverrideResponse(TimeSlotOverride override) {
        String employeeName = null;
        if (override.getEmployeeId() != null) {
            employeeName = employeeRepository.findByIdAndDeletedFalse(override.getEmployeeId())
                    .map(Employee::getName)
                    .orElse(null);
        }

        return TimeSlotOverrideResponse.builder()
                .id(override.getId())
                .businessId(override.getBusinessId())
                .employeeId(override.getEmployeeId())
                .employeeName(employeeName)
                .overrideDate(override.getOverrideDate())
                .overrideType(override.getOverrideType())
                .startTime(override.getStartTime())
                .endTime(override.getEndTime())
                .reason(override.getReason())
                .createdAt(override.getCreatedAt())
                .updatedAt(override.getUpdatedAt())
                .build();
    }
}
