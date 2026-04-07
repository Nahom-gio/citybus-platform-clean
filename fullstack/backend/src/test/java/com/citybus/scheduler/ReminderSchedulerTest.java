package com.citybus.scheduler;

import com.citybus.entity.BusRoute;
import com.citybus.entity.BusStop;
import com.citybus.entity.ReminderPreference;
import com.citybus.entity.Reservation;
import com.citybus.entity.User;
import com.citybus.repository.ReminderPreferenceRepository;
import com.citybus.repository.ReservationRepository;
import com.citybus.service.QueueService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReminderSchedulerTest {

    @Test
    void skipsDuringDoNotDisturb() {
        ReminderPreferenceRepository prefRepo = Mockito.mock(ReminderPreferenceRepository.class);
        ReservationRepository reservationRepository = Mockito.mock(ReservationRepository.class);
        QueueService queueService = Mockito.mock(QueueService.class);
        ReminderScheduler scheduler = new ReminderScheduler(prefRepo, reservationRepository, queueService);
        scheduler.setNowSupplier(() -> OffsetDateTime.parse("2024-01-01T12:00:00Z"));

        ReminderPreference pref = new ReminderPreference();
        pref.setLeadMinutes(10);
        pref.setEnabled(true);
        pref.setDndStart("11:00");
        pref.setDndEnd("13:00");
        pref.setRoute(new BusRoute());
        pref.getRoute().setId(1L);
        pref.setUser(new User());
        pref.getUser().setId(5L);
        when(prefRepo.findByEnabledTrue()).thenReturn(List.of(pref));
        when(reservationRepository.findStartingBetween(Mockito.any(), Mockito.any())).thenReturn(List.of());

        scheduler.scheduleReminders();

        Mockito.verify(queueService, Mockito.never()).enqueue(Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void enqueuesReminderWhenWindowMatches() {
        ReminderPreferenceRepository prefRepo = Mockito.mock(ReminderPreferenceRepository.class);
        ReservationRepository reservationRepository = Mockito.mock(ReservationRepository.class);
        QueueService queueService = Mockito.mock(QueueService.class);
        ReminderScheduler scheduler = new ReminderScheduler(prefRepo, reservationRepository, queueService);
        scheduler.setNowSupplier(() -> OffsetDateTime.parse("2024-01-01T08:00:00Z"));

        ReminderPreference pref = new ReminderPreference();
        pref.setLeadMinutes(10);
        pref.setEnabled(true);
        pref.setDndStart("22:00");
        pref.setDndEnd("07:00");
        BusRoute route = new BusRoute();
        route.setId(1L);
        pref.setRoute(route);
        User user = new User();
        user.setId(9L);
        pref.setUser(user);
        when(prefRepo.findByEnabledTrue()).thenReturn(List.of(pref));

        Reservation reservation = new Reservation();
        reservation.setRoute(route);
        reservation.setUser(user);
        reservation.setStartTime(OffsetDateTime.parse("2024-01-01T08:10:30Z"));
        reservation.setStop(new BusStop());
        when(reservationRepository.findStartingBetween(Mockito.any(), Mockito.any())).thenReturn(List.of(reservation));

        scheduler.scheduleReminders();

        verify(queueService).enqueue(Mockito.eq("REMINDER_DUE"), Mockito.anyMap(), Mockito.any());
    }
}
