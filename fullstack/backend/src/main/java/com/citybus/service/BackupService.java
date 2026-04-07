package com.citybus.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

@Service
public class BackupService {
    private static final Logger log = LoggerFactory.getLogger(BackupService.class);

    public String triggerBackup() {
        try {
            ProcessBuilder builder = new ProcessBuilder("/bin/sh", "scripts/backup_postgres.sh");
            builder.directory(new File("/app"));
            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                StringBuilder output = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
                process.waitFor();
                return output.toString();
            }
        } catch (Exception ex) {
            log.error("Backup failed", ex);
            throw new IllegalStateException("Backup failed");
        }
    }
}
