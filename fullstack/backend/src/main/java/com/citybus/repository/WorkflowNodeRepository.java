package com.citybus.repository;

import com.citybus.entity.WorkflowDefinition;
import com.citybus.entity.WorkflowNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowNodeRepository extends JpaRepository<WorkflowNode, Long> {
    List<WorkflowNode> findByDefinitionOrderByOrderIndexAsc(WorkflowDefinition definition);
    Optional<WorkflowNode> findByDefinitionAndNodeKey(WorkflowDefinition definition, String nodeKey);
}
