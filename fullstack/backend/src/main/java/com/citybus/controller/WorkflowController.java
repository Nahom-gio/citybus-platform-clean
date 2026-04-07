package com.citybus.controller;

import com.citybus.dto.WorkflowActionRequest;
import com.citybus.dto.WorkflowBatchActionRequest;
import com.citybus.dto.WorkflowTaskDto;
import com.citybus.entity.User;
import com.citybus.repository.UserRepository;
import com.citybus.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@PreAuthorize("hasAnyRole('DISPATCHER','ADMIN')")
public class WorkflowController {
    private final WorkflowService workflowService;
    private final UserRepository userRepository;

    public WorkflowController(WorkflowService workflowService, UserRepository userRepository) {
        this.workflowService = workflowService;
        this.userRepository = userRepository;
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<WorkflowTaskDto>> tasks(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(workflowService.listTasks(resolvePrimaryRole(principal)));
    }

    @PostMapping("/tasks/{taskId}/actions")
    public ResponseEntity<Void> act(@PathVariable Long taskId,
                                    @AuthenticationPrincipal UserDetails principal,
                                    @Valid @RequestBody WorkflowActionRequest request) {
        workflowService.actOnTask(resolveUser(principal).getId(), taskId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/tasks/batch")
    public ResponseEntity<Void> batch(@AuthenticationPrincipal UserDetails principal,
                                      @Valid @RequestBody WorkflowBatchActionRequest request) {
        workflowService.batchAct(resolveUser(principal).getId(), request);
        return ResponseEntity.ok().build();
    }

    private User resolveUser(UserDetails principal) {
        return userRepository.findByUsername(principal.getUsername()).orElseThrow();
    }

    private String resolvePrimaryRole(UserDetails principal) {
        return principal.getAuthorities().stream().findFirst().map(auth -> auth.getAuthority().replace("ROLE_", "")).orElse("DISPATCHER");
    }
}
