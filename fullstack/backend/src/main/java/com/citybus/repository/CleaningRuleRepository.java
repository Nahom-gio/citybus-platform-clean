package com.citybus.repository;

import com.citybus.entity.CleaningRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CleaningRuleRepository extends JpaRepository<CleaningRule, Long> {
    List<CleaningRule> findByActiveTrueAndFieldName(String fieldName);
}
