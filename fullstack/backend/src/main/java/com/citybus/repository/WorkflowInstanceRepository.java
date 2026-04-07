package com.citybus.repository;

import com.citybus.entity.WorkflowDefinition;
import com.citybus.entity.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {
    List<WorkflowInstance> findByDefinition(WorkflowDefinition definition);
}
