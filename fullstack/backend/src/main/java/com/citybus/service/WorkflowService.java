package com.citybus.service;

import com.citybus.dto.WorkflowActionRequest;
import com.citybus.dto.WorkflowBatchActionRequest;
import com.citybus.dto.WorkflowTaskDto;
import com.citybus.entity.*;
import com.citybus.repository.UserRepository;
import com.citybus.repository.WorkflowActionRepository;
import com.citybus.repository.WorkflowEscalationRepository;
import com.citybus.repository.WorkflowInstanceRepository;
import com.citybus.repository.WorkflowNodeRepository;
import com.citybus.repository.WorkflowTaskRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkflowService {
    private final WorkflowTaskRepository taskRepository;
    private final WorkflowActionRepository actionRepository;
    private final WorkflowInstanceRepository instanceRepository;
    private final WorkflowNodeRepository nodeRepository;
    private final UserRepository userRepository;
    private final WorkflowEscalationRepository escalationRepository;
    private final QueueService queueService;
    private final ObjectMapper objectMapper;

    public WorkflowService(WorkflowTaskRepository taskRepository,
                           WorkflowActionRepository actionRepository,
                           WorkflowInstanceRepository instanceRepository,
                           WorkflowNodeRepository nodeRepository,
                           WorkflowEscalationRepository escalationRepository,
                           UserRepository userRepository,
                           QueueService queueService,
                           ObjectMapper objectMapper) {
        this.taskRepository = taskRepository;
        this.actionRepository = actionRepository;
        this.instanceRepository = instanceRepository;
        this.nodeRepository = nodeRepository;
        this.escalationRepository = escalationRepository;
        this.userRepository = userRepository;
        this.queueService = queueService;
        this.objectMapper = objectMapper;
    }

    public List<WorkflowTaskDto> listTasks(String role) {
        return taskRepository.findByAssigneeRoleAndStatus(role, WorkflowTaskStatus.PENDING).stream()
                .map(task -> new WorkflowTaskDto(task.getId(), task.getInstance().getId(),
                        task.getNode().getNodeKey(), task.getStatus().name(), task.getDueAt(),
                        task.isEscalated(), task.getInstance().getTraceId()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void actOnTask(Long actorId, Long taskId, WorkflowActionRequest request) {
        WorkflowTask task = taskRepository.findById(taskId).orElseThrow();
        WorkflowTaskStatus resultingStatus = switch (request.getAction().toUpperCase()) {
            case "APPROVE" -> WorkflowTaskStatus.APPROVED;
            case "REJECT" -> WorkflowTaskStatus.REJECTED;
            case "RETURN" -> WorkflowTaskStatus.RETURNED;
            default -> throw new IllegalArgumentException("Unsupported action");
        };
        task.setStatus(resultingStatus);
        actionRepository.save(buildAction(actorId, task, request.getAction(), request.getComment()));
        taskRepository.save(task);
        progressInstance(task, resultingStatus);
    }

    @Transactional
    public void batchAct(Long actorId, WorkflowBatchActionRequest request) {
        for (Long taskId : request.getTaskIds()) {
            WorkflowActionRequest single = new WorkflowActionRequest();
            single.setAction(request.getAction());
            single.setComment(request.getComment());
            actOnTask(actorId, taskId, single);
        }
    }

    private WorkflowAction buildAction(Long actorId, WorkflowTask task, String action, String comment) {
        WorkflowAction log = new WorkflowAction();
        log.setTask(task);
        log.setActorId(actorId);
        log.setAction(action.toUpperCase(Locale.ROOT));
        log.setComment(comment);
        log.setCreatedAt(OffsetDateTime.now());
        return log;
    }

    private void progressInstance(WorkflowTask task, WorkflowTaskStatus status) {
        WorkflowInstance instance = task.getInstance();
        if (status == WorkflowTaskStatus.APPROVED) {
            List<String> nextNodes = readNextNodes(task.getNode());
            if (nextNodes.isEmpty()) {
                instance.setStatus(WorkflowInstanceStatus.COMPLETED);
                instanceRepository.save(instance);
                return;
            }
            for (String nodeKey : nextNodes) {
                WorkflowNode node = nodeRepository.findByDefinitionAndNodeKey(instance.getDefinition(), nodeKey)
                        .orElseThrow();
                createTaskForNode(instance, node);
            }
        } else if (status == WorkflowTaskStatus.REJECTED) {
            instance.setStatus(WorkflowInstanceStatus.REJECTED);
            instanceRepository.save(instance);
        } else if (status == WorkflowTaskStatus.RETURNED) {
            instance.setStatus(WorkflowInstanceStatus.RETURNED);
            instanceRepository.save(instance);
        }
    }

    private void createTaskForNode(WorkflowInstance instance, WorkflowNode node) {
        try {
            JsonNode config = objectMapper.readTree(node.getConfigJson() == null ? "{}" : node.getConfigJson());
            String assigneeRole = config.path("assigneeRole").asText("DISPATCHER");
            int slaHours = config.path("slaHours").asInt(24);
            WorkflowTask newTask = new WorkflowTask();
            newTask.setInstance(instance);
            newTask.setNode(node);
            newTask.setAssigneeRole(assigneeRole);
            newTask.setStatus(WorkflowTaskStatus.PENDING);
            newTask.setDueAt(OffsetDateTime.now().plusHours(slaHours));
            newTask.setEscalated(false);
            if (config.path("parallelGroup").isTextual()) {
                newTask.setParallelGroup(config.path("parallelGroup").asText());
            }
            taskRepository.save(newTask);
        } catch (Exception e) {
            throw new IllegalStateException("Invalid workflow config");
        }
    }

    private List<String> readNextNodes(WorkflowNode node) {
        try {
            JsonNode config = objectMapper.readTree(node.getConfigJson() == null ? "{}" : node.getConfigJson());
            List<String> next = new ArrayList<>();
            if (config.has("next")) {
                config.get("next").forEach(n -> next.add(n.asText()));
            }
            return next;
        } catch (Exception e) {
            return List.of();
        }
    }

    @Transactional
    public void escalateOverdueTasks() {
        List<WorkflowTask> overdue = taskRepository.findByStatusAndDueAtBefore(
                WorkflowTaskStatus.PENDING, OffsetDateTime.now().minusHours(24));
        for (WorkflowTask task : overdue) {
            task.setEscalated(true);
            taskRepository.save(task);
            Long adminUserId = resolveAdminUserId();
            WorkflowEscalation escalation = new WorkflowEscalation();
            escalation.setTask(task);
            escalation.setRuleName("24H_TIMEOUT");
            escalation.setTriggeredAt(OffsetDateTime.now());
            escalation.setStatus("OPEN");
            escalationRepository.save(escalation);
            queueService.enqueue("WORKFLOW_ESCALATION",
                    Map.of("taskId", task.getId(), "userId", adminUserId != null ? adminUserId : 1L),
                    task.getInstance().getTraceId());
        }
    }

    private Long resolveAdminUserId() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream().anyMatch(role -> role.getCode() == RoleType.ADMIN))
                .map(User::getId)
                .findFirst()
                .orElse(null);
    }
}
