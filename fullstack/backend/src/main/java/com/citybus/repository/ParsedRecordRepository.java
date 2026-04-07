package com.citybus.repository;

import com.citybus.entity.ParsedRecord;
import com.citybus.entity.SourceImport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParsedRecordRepository extends JpaRepository<ParsedRecord, Long> {
    List<ParsedRecord> findBySourceImport(SourceImport sourceImport);
}
