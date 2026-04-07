package com.citybus.controller;

import com.citybus.dto.ReminderPreferenceDto;
import com.citybus.entity.User;
import com.citybus.repository.UserRepository;
import com.citybus.service.ReminderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passenger/reminders")
public class ReminderController {
    private final ReminderService reminderService;
    private final UserRepository userRepository;

    public ReminderController(ReminderService reminderService, UserRepository userRepository) {
        this.reminderService = reminderService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<ReminderPreferenceDto>> list(@AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByUsername(principal.getUsername()).orElseThrow();
        return ResponseEntity.ok(reminderService.listPreferences(user.getId()));
    }

    @PutMapping
    public ResponseEntity<ReminderPreferenceDto> upsert(@AuthenticationPrincipal UserDetails principal,
                                                        @Valid @RequestBody ReminderPreferenceDto dto) {
        User user = userRepository.findByUsername(principal.getUsername()).orElseThrow();
        return ResponseEntity.ok(reminderService.upsert(user.getId(), dto));
    }
}
