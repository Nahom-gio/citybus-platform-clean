package com.citybus.repository;

import com.citybus.entity.ReminderPreference;
import com.citybus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReminderPreferenceRepository extends JpaRepository<ReminderPreference, Long> {
    Optional<ReminderPreference> findByUserIdAndRouteId(Long userId, Long routeId);
    List<ReminderPreference> findByEnabledTrue();
    List<ReminderPreference> findByUser(User user);
}
