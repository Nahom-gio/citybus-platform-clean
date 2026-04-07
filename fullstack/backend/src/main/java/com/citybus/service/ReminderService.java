package com.citybus.service;

import com.citybus.dto.ReminderPreferenceDto;
import com.citybus.entity.BusRoute;
import com.citybus.entity.ReminderPreference;
import com.citybus.entity.User;
import com.citybus.repository.BusRouteRepository;
import com.citybus.repository.ReminderPreferenceRepository;
import com.citybus.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReminderService {
    private final ReminderPreferenceRepository reminderPreferenceRepository;
    private final BusRouteRepository busRouteRepository;
    private final UserRepository userRepository;

    public ReminderService(ReminderPreferenceRepository reminderPreferenceRepository,
                           BusRouteRepository busRouteRepository,
                           UserRepository userRepository) {
        this.reminderPreferenceRepository = reminderPreferenceRepository;
        this.busRouteRepository = busRouteRepository;
        this.userRepository = userRepository;
    }

    public List<ReminderPreferenceDto> listPreferences(Long userId) {
        return reminderPreferenceRepository.findByUser(userRepository.getReferenceById(userId)).stream()
                .map(pref -> {
                    ReminderPreferenceDto dto = new ReminderPreferenceDto();
                    dto.setRouteId(pref.getRoute().getId());
                    dto.setEnabled(pref.isEnabled());
                    dto.setLeadMinutes(pref.getLeadMinutes());
                    dto.setDndStart(pref.getDndStart());
                    dto.setDndEnd(pref.getDndEnd());
                    return dto;
                }).collect(Collectors.toList());
    }

    @Transactional
    public ReminderPreferenceDto upsert(Long userId, ReminderPreferenceDto dto) {
        User user = userRepository.findById(userId).orElseThrow();
        BusRoute route = busRouteRepository.findById(dto.getRouteId()).orElseThrow();
        LocalTime.parse(dto.getDndStart());
        LocalTime.parse(dto.getDndEnd());
        ReminderPreference preference = reminderPreferenceRepository.findByUserIdAndRouteId(userId, route.getId())
                .orElseGet(ReminderPreference::new);
        preference.setUser(user);
        preference.setRoute(route);
        preference.setEnabled(dto.isEnabled());
        preference.setLeadMinutes(dto.getLeadMinutes());
        preference.setDndStart(dto.getDndStart());
        preference.setDndEnd(dto.getDndEnd());
        reminderPreferenceRepository.save(preference);
        return dto;
    }
}
