package com.citybus.service;

import com.citybus.dto.ImportRequestDto;
import com.citybus.dto.ParsedRecordDto;
import com.citybus.entity.*;
import com.citybus.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ParserService {
    private final SourceImportRepository sourceImportRepository;
    private final ParsedRecordRepository parsedRecordRepository;
    private final ParsedRecordAuditRepository parsedRecordAuditRepository;
    private final CleaningRuleRepository cleaningRuleRepository;
    private final FieldDictionaryRepository fieldDictionaryRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public ParserService(SourceImportRepository sourceImportRepository,
                         ParsedRecordRepository parsedRecordRepository,
                         ParsedRecordAuditRepository parsedRecordAuditRepository,
                         CleaningRuleRepository cleaningRuleRepository,
                         FieldDictionaryRepository fieldDictionaryRepository,
                         AuditService auditService,
                         ObjectMapper objectMapper) {
        this.sourceImportRepository = sourceImportRepository;
        this.parsedRecordRepository = parsedRecordRepository;
        this.parsedRecordAuditRepository = parsedRecordAuditRepository;
        this.cleaningRuleRepository = cleaningRuleRepository;
        this.fieldDictionaryRepository = fieldDictionaryRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Long ingest(Long actorId, String actorName, ImportRequestDto dto) {
        SourceImport sourceImport = new SourceImport();
        sourceImport.setSourceType(dto.getSourceType());
        sourceImport.setSourceVersion(dto.getSourceVersion());
        sourceImport.setParserVersion(dto.getParserVersion());
        sourceImport.setMappingVersion(dto.getMappingVersion());
        sourceImport.setFileReference(dto.getSourceType() + "-inline");
        sourceImport.setImportedBy(actorName);
        sourceImport.setImportedAt(OffsetDateTime.now());
        sourceImport.setTraceId(UUID.randomUUID().toString());
        sourceImportRepository.save(sourceImport);

        List<Map<String, Object>> records = parsePayload(dto.getPayload());
        List<CleaningRule> activeRules = cleaningRuleRepository.findAll();
        for (Map<String, Object> record : records) {
            Map<String, Object> mapped = applyFieldMapping(record, dto.getFieldMapping());
            Map<String, Object> cleaned = clean(mapped, activeRules);
            ParsedRecord parsed = new ParsedRecord();
            parsed.setSourceImport(sourceImport);
            parsed.setRawPayload(writeJson(record));
            parsed.setCleanedPayload(writeJson(cleaned));
            parsed.setStatus("CLEANED");
            parsed.setProcessedAt(OffsetDateTime.now());
            parsedRecordRepository.save(parsed);
            recordAudits(parsed, record, cleaned, activeRules);
        }
        auditService.record(actorId, actorName, "IMPORT", "SourceImport", sourceImport.getId().toString(), dto.getSourceType());
        return sourceImport.getId();
    }

    public List<ParsedRecordDto> listRecords(Long importId) {
        SourceImport sourceImport = sourceImportRepository.findById(importId).orElseThrow();
        return parsedRecordRepository.findBySourceImport(sourceImport).stream()
                .map(r -> new ParsedRecordDto(r.getId(), r.getRawPayload(), r.getCleanedPayload(), r.getStatus()))
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> parsePayload(String payload) {
        try {
            if (payload.trim().startsWith("<")) {
                return List.of(Map.of("html", payload));
            }
            return objectMapper.readValue(payload, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception ex) {
            return List.of(Map.of("raw", payload));
        }
    }

    private Map<String, Object> applyFieldMapping(Map<String, Object> source, Map<String, String> mapping) {
        Map<String, Object> mapped = new HashMap<>();
        mapping.forEach((target, sourceField) -> mapped.put(target, source.getOrDefault(sourceField, null)));
        return mapped;
    }

    private Map<String, Object> clean(Map<String, Object> mapped, List<CleaningRule> rules) {
        Map<String, Object> output = new HashMap<>(mapped);
        for (CleaningRule rule : rules) {
            if (!rule.isActive()) {
                continue;
            }
            Object value = output.get(rule.getFieldName());
            if (value == null) {
                continue;
            }
            switch (rule.getRuleType()) {
                case "NORMALIZE_AREA" -> output.put(rule.getFieldName(), normalizeArea(value.toString(), rule.getConfigJson()));
                case "NORMALIZE_PRICE" -> output.put(rule.getFieldName(), normalizePrice(value.toString(), rule.getConfigJson()));
                case "DICT_REPLACE" -> output.put(rule.getFieldName(), dictionaryReplace(rule.getFieldName(), value.toString()));
                default -> {
                }
            }
        }
        return output;
    }

    private String writeJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return "{}";
        }
    }

    private double normalizeArea(String input, String configJson) {
        double value = Double.parseDouble(input.replaceAll("[^0-9.]", ""));
        if (configJson != null && configJson.contains("sqft")) {
            return Math.round(value * 0.092903 * 100.0) / 100.0;
        }
        return value;
    }

    private double normalizePrice(String input, String configJson) {
        double value = Double.parseDouble(input.replaceAll("[^0-9.]", ""));
        if (configJson != null && configJson.contains("USD")) {
            return Math.round(value * 7.0 * 100.0) / 100.0;
        }
        return value;
    }

    private String dictionaryReplace(String field, String value) {
        return fieldDictionaryRepository.findByCategory(field).stream()
                .filter(dict -> dict.getDictKey().equalsIgnoreCase(value))
                .map(FieldDictionary::getDictValue)
                .findFirst()
                .orElse(value);
    }

    private void recordAudits(ParsedRecord record, Map<String, Object> raw, Map<String, Object> cleaned, List<CleaningRule> rules) {
        for (CleaningRule rule : rules) {
            if (!rule.isActive()) {
                continue;
            }
            ParsedRecordAudit audit = new ParsedRecordAudit();
            audit.setRecord(record);
            audit.setRule(rule);
            audit.setResult("Applied");
            audit.setCreatedAt(OffsetDateTime.now());
            parsedRecordAuditRepository.save(audit);
        }
    }
}
