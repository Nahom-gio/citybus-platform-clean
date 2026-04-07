package com.citybus.scheduler;

import com.citybus.entity.ReminderPreference;
import com.citybus.entity.Reservation;
import com.citybus.repository.ReminderPreferenceRepository;
import com.citybus.repository.ReservationRepository;
import com.citybus.service.QueueService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class ReminderScheduler {
    private final ReminderPreferenceRepository preferenceRepository;
    private final ReservationRepository reservationRepository;
    private final QueueService queueService;

    private Supplier<OffsetDateTime> nowSupplier = OffsetDateTime::now;

    public ReminderScheduler(ReminderPreferenceRepository preferenceRepository,
                             ReservationRepository reservationRepository,
                             QueueService queueService) {
        this.preferenceRepository = preferenceRepository;
        this.reservationRepository = reservationRepository;
        this.queueService = queueService;
    }

    @Scheduled(fixedDelayString = "PT1M")
    public void scheduleReminders() {
        OffsetDateTime now = nowSupplier.get();
        LocalTime currentTime = now.toLocalTime();
        List<ReminderPreference> prefs = preferenceRepository.findByEnabledTrue();
        for (ReminderPreference pref : prefs) {
            OffsetDateTime windowStart = now.plusMinutes(pref.getLeadMinutes());
            OffsetDateTime windowEnd = windowStart.plusMinutes(1);
            List<Reservation> reservations = reservationRepository.findStartingBetween(windowStart, windowEnd);
            for (Reservation reservation : reservations) {
                if (!reservation.getRoute().getId().equals(pref.getRoute().getId())) {
                    continue;
                }
                if (withinDnd(pref, currentTime)) {
                    continue;
                }
                queueService.enqueue("REMINDER_DUE",
                        Map.of("userId", reservation.getUser().getId(),
                                "message", "Route " + reservation.getRoute().getRouteNumber() + " starting soon"),
                        reservation.getUser().getUsername());
            }
        }
    }

    boolean withinDnd(ReminderPreference pref, LocalTime now) {
        LocalTime start = LocalTime.parse(pref.getDndStart());
        LocalTime end = LocalTime.parse(pref.getDndEnd());
        if (start.isBefore(end)) {
            return !now.isBefore(start) && !now.isAfter(end);
        }
        return now.isAfter(start) || now.isBefore(end);
    }

    void setNowSupplier(Supplier<OffsetDateTime> supplier) {
        this.nowSupplier = supplier;
    }
}
