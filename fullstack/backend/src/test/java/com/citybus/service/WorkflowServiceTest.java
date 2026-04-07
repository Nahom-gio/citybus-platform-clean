package com.citybus.service;

import com.citybus.dto.WorkflowActionRequest;
import com.citybus.entity.*;
import com.citybus.repository.UserRepository;
import com.citybus.repository.WorkflowActionRepository;
import com.citybus.repository.WorkflowEscalationRepository;
import com.citybus.repository.WorkflowInstanceRepository;
import com.citybus.repository.WorkflowNodeRepository;
import com.citybus.repository.WorkflowTaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WorkflowServiceTest {

    private WorkflowTaskRepository taskRepository;
    private WorkflowActionRepository actionRepository;
    private WorkflowInstanceRepository instanceRepository;
    private WorkflowNodeRepository nodeRepository;
    private QueueService queueService;
    private UserRepository userRepository;
    private WorkflowEscalationRepository escalationRepository;
    private WorkflowService workflowService;

    @BeforeEach
    void init() {
        taskRepository = Mockito.mock(WorkflowTaskRepository.class);
        actionRepository = Mockito.mock(WorkflowActionRepository.class);
        instanceRepository = Mockito.mock(WorkflowInstanceRepository.class);
        nodeRepository = Mockito.mock(WorkflowNodeRepository.class);
        queueService = Mockito.mock(QueueService.class);
        userRepository = Mockito.mock(UserRepository.class);
        escalationRepository = Mockito.mock(WorkflowEscalationRepository.class);
        workflowService = new WorkflowService(taskRepository, actionRepository, instanceRepository, nodeRepository, escalationRepository, userRepository, queueService, new ObjectMapper());
    }

    @Test
    void approvesTaskAndCreatesNext() {
        WorkflowDefinition definition = new WorkflowDefinition();
        WorkflowInstance instance = new WorkflowInstance();
        instance.setDefinition(definition);
        instance.setStatus(WorkflowInstanceStatus.RUNNING);
        instance.setTraceId("trace");
        WorkflowNode currentNode = new WorkflowNode();
        currentNode.setDefinition(definition);
        currentNode.setConfigJson("{\"next\":[\"qc\"],\"assigneeRole\":\"DISPATCHER\"}");
        WorkflowTask task = new WorkflowTask();
        task.setId(1L);
        task.setInstance(instance);
        task.setNode(currentNode);
        task.setStatus(WorkflowTaskStatus.PENDING);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        WorkflowNode nextNode = new WorkflowNode();
        nextNode.setDefinition(definition);
        nextNode.setNodeKey("qc");
        nextNode.setConfigJson("{\"assigneeRole\":\"DISPATCHER\"}");
        when(nodeRepository.findByDefinitionAndNodeKey(definition, "qc")).thenReturn(Optional.of(nextNode));

        WorkflowActionRequest request = new WorkflowActionRequest();
        request.setAction("APPROVE");
        workflowService.actOnTask(9L, 1L, request);

        ArgumentCaptor<WorkflowTask> captor = ArgumentCaptor.forClass(WorkflowTask.class);
        verify(taskRepository, atLeastOnce()).save(captor.capture());
        assertThat(captor.getAllValues()).anyMatch(saved -> saved.getNode() == nextNode && saved.getStatus() == WorkflowTaskStatus.PENDING);
    }
}
