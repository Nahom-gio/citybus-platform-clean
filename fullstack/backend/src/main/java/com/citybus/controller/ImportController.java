package com.citybus.controller;

import com.citybus.dto.ImportRequestDto;
import com.citybus.dto.ParsedRecordDto;
import com.citybus.entity.User;
import com.citybus.repository.UserRepository;
import com.citybus.service.ParserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/imports")
@PreAuthorize("hasAnyRole('DISPATCHER','ADMIN')")
public class ImportController {
    private final ParserService parserService;
    private final UserRepository userRepository;

    public ImportController(ParserService parserService, UserRepository userRepository) {
        this.parserService = parserService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<Long> ingest(@AuthenticationPrincipal UserDetails principal,
                                       @Valid @RequestBody ImportRequestDto dto) {
        User user = userRepository.findByUsername(principal.getUsername()).orElseThrow();
        return ResponseEntity.ok(parserService.ingest(user.getId(), user.getDisplayName(), dto));
    }

    @GetMapping("/{importId}/records")
    public ResponseEntity<List<ParsedRecordDto>> records(@PathVariable Long importId) {
        return ResponseEntity.ok(parserService.listRecords(importId));
    }
}
