package com.citybus.controller;

import com.citybus.dto.*;
import com.citybus.entity.CleaningRule;
import com.citybus.entity.FieldDictionary;
import com.citybus.entity.NotificationTemplate;
import com.citybus.repository.CleaningRuleRepository;
import com.citybus.repository.FieldDictionaryRepository;
import com.citybus.repository.NotificationTemplateRepository;
import com.citybus.service.BackupService;
import com.citybus.service.DiagnosticsService;
import com.citybus.service.SettingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final SettingService settingService;
    private final NotificationTemplateRepository templateRepository;
    private final FieldDictionaryRepository dictionaryRepository;
    private final CleaningRuleRepository cleaningRuleRepository;
    private final DiagnosticsService diagnosticsService;
    private final BackupService backupService;

    public AdminController(SettingService settingService,
                           NotificationTemplateRepository templateRepository,
                           FieldDictionaryRepository dictionaryRepository,
                           CleaningRuleRepository cleaningRuleRepository,
                           DiagnosticsService diagnosticsService,
                           BackupService backupService) {
        this.settingService = settingService;
        this.templateRepository = templateRepository;
        this.dictionaryRepository = dictionaryRepository;
        this.cleaningRuleRepository = cleaningRuleRepository;
        this.diagnosticsService = diagnosticsService;
        this.backupService = backupService;
    }

    @PutMapping("/settings/ranking-weights")
    public ResponseEntity<Void> updateRanking(@Valid @RequestBody RankingWeightRequest request) {
        settingService.upsert("search.weight.frequency", String.valueOf(request.getFrequencyWeight()), "admin");
        settingService.upsert("search.weight.popularity", String.valueOf(request.getPopularityWeight()), "admin");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/templates")
    public ResponseEntity<List<NotificationTemplate>> templates() {
        return ResponseEntity.ok(templateRepository.findAll());
    }

    @PostMapping("/templates")
    public ResponseEntity<NotificationTemplate> createTemplate(@Valid @RequestBody NotificationTemplateRequest request) {
        NotificationTemplate template = new NotificationTemplate();
        template.setName(request.getName());
        template.setCategory(request.getCategory());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        template.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(templateRepository.save(template));
    }

    @PutMapping("/templates/{id}")
    public ResponseEntity<NotificationTemplate> updateTemplate(@PathVariable Long id,
                                                               @Valid @RequestBody NotificationTemplateRequest request) {
        NotificationTemplate template = templateRepository.findById(id).orElseThrow();
        template.setCategory(request.getCategory());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        template.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(templateRepository.save(template));
    }

    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        templateRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/dictionaries")
    public ResponseEntity<FieldDictionary> createDictionary(@Valid @RequestBody FieldDictionaryRequest request) {
        FieldDictionary dictionary = new FieldDictionary();
        dictionary.setCategory(request.getCategory());
        dictionary.setDictKey(request.getDictKey());
        dictionary.setDictValue(request.getDictValue());
        dictionary.setVersion(request.getVersion());
        dictionary.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(dictionaryRepository.save(dictionary));
    }

    @GetMapping("/dictionaries")
    public ResponseEntity<List<FieldDictionary>> dictionaries() {
        return ResponseEntity.ok(dictionaryRepository.findAll());
    }

    @PutMapping("/dictionaries/{id}")
    public ResponseEntity<FieldDictionary> updateDictionary(@PathVariable Long id,
                                                            @Valid @RequestBody FieldDictionaryRequest request) {
        FieldDictionary dictionary = dictionaryRepository.findById(id).orElseThrow();
        dictionary.setCategory(request.getCategory());
        dictionary.setDictKey(request.getDictKey());
        dictionary.setDictValue(request.getDictValue());
        dictionary.setVersion(request.getVersion());
        dictionary.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(dictionaryRepository.save(dictionary));
    }

    @DeleteMapping("/dictionaries/{id}")
    public ResponseEntity<Void> deleteDictionary(@PathVariable Long id) {
        dictionaryRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cleaning-rules")
    public ResponseEntity<CleaningRule> createRule(@Valid @RequestBody CleaningRuleRequest request) {
        CleaningRule rule = new CleaningRule();
        rule.setName(request.getName());
        rule.setFieldName(request.getFieldName());
        rule.setRuleType(request.getRuleType());
        rule.setConfigJson(request.getConfigJson());
        rule.setActive(request.isActive());
        rule.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(cleaningRuleRepository.save(rule));
    }

    @GetMapping("/cleaning-rules")
    public ResponseEntity<List<CleaningRule>> rules() {
        return ResponseEntity.ok(cleaningRuleRepository.findAll());
    }

    @PutMapping("/cleaning-rules/{id}")
    public ResponseEntity<CleaningRule> updateRule(@PathVariable Long id,
                                                   @Valid @RequestBody CleaningRuleRequest request) {
        CleaningRule rule = cleaningRuleRepository.findById(id).orElseThrow();
        rule.setName(request.getName());
        rule.setFieldName(request.getFieldName());
        rule.setRuleType(request.getRuleType());
        rule.setConfigJson(request.getConfigJson());
        rule.setActive(request.isActive());
        rule.setUpdatedAt(OffsetDateTime.now());
        return ResponseEntity.ok(cleaningRuleRepository.save(rule));
    }

    @DeleteMapping("/cleaning-rules/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        cleaningRuleRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/diagnostics/alerts")
    public ResponseEntity<List<DiagnosticsAlertDto>> alerts() {
        return ResponseEntity.ok(diagnosticsService.listAlerts());
    }

    @GetMapping("/diagnostics/queue")
    public ResponseEntity<QueueStatsDto> queue() {
        return ResponseEntity.ok(diagnosticsService.queueStats());
    }

    @PostMapping("/backups/trigger")
    public ResponseEntity<String> triggerBackup() {
        return ResponseEntity.ok(backupService.triggerBackup());
    }
}
