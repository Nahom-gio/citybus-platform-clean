package com.citybus.repository;

import com.citybus.entity.ParsedRecordAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParsedRecordAuditRepository extends JpaRepository<ParsedRecordAudit, Long> {
}
