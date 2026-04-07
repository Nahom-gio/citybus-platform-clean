package com.citybus.repository;

import com.citybus.entity.DiagnosticsReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosticsReportRepository extends JpaRepository<DiagnosticsReport, Long> {
}
