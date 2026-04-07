package com.citybus.service;

import com.citybus.entity.SystemSetting;
import com.citybus.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class SettingService {
    private final SystemSettingRepository repository;

    public SettingService(SystemSettingRepository repository) {
        this.repository = repository;
    }

    public double getWeight(String key, double defaultValue) {
        return repository.findByKeyName(key)
                .map(setting -> Double.parseDouble(setting.getValue()))
                .orElse(defaultValue);
    }

    public void upsert(String key, String value, String updatedBy) {
        SystemSetting setting = repository.findByKeyName(key).orElseGet(SystemSetting::new);
        setting.setKeyName(key);
        setting.setValue(value);
        setting.setUpdatedAt(OffsetDateTime.now());
        setting.setUpdatedBy(updatedBy);
        repository.save(setting);
    }
}
