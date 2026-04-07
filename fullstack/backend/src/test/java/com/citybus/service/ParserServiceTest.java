package com.citybus.service;

import com.citybus.dto.ImportRequestDto;
import com.citybus.dto.ParsedRecordDto;
import com.citybus.entity.CleaningRule;
import com.citybus.entity.FieldDictionary;
import com.citybus.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ParserServiceTest {

    private ParserService parserService;
    private ParsedRecordRepository parsedRecordRepository;
    private ParsedRecordAuditRepository auditRepository;

    @BeforeEach
    void setup() {
        SourceImportRepository sourceImportRepository = Mockito.mock(SourceImportRepository.class);
        when(sourceImportRepository.save(Mockito.any())).thenAnswer(invocation -> {
            var entity = invocation.getArgument(0, com.citybus.entity.SourceImport.class);
            entity.setId(entity.getId() == null ? 1L : entity.getId());
            return entity;
        });
        parsedRecordRepository = Mockito.mock(ParsedRecordRepository.class);
        auditRepository = Mockito.mock(ParsedRecordAuditRepository.class);
        CleaningRuleRepository cleaningRuleRepository = Mockito.mock(CleaningRuleRepository.class);
        FieldDictionaryRepository dictionaryRepository = Mockito.mock(FieldDictionaryRepository.class);
        AuditService auditService = Mockito.mock(AuditService.class);
        when(cleaningRuleRepository.findAll()).thenReturn(List.of(rule("NORMALIZE_AREA")));
        when(dictionaryRepository.findByCategory(Mockito.anyString())).thenReturn(List.of(new FieldDictionary()));
        parserService = new ParserService(sourceImportRepository, parsedRecordRepository, auditRepository,
                cleaningRuleRepository, dictionaryRepository, auditService, new ObjectMapper());
    }

    @Test
    void cleansAreaField() {
        ImportRequestDto dto = new ImportRequestDto();
        dto.setSourceType("JSON");
        dto.setSourceVersion("1");
        dto.setParserVersion("1");
        dto.setMappingVersion("1");
        dto.setPayload("[{\"area\":\"100 sqft\"}]");
        dto.setFieldMapping(Map.of("area", "area"));

        Long importId = parserService.ingest(1L, "tester", dto);

        assertThat(importId).isNotNull();
        Mockito.verify(parsedRecordRepository, Mockito.atLeastOnce()).save(Mockito.argThat(record -> record.getCleanedPayload().contains("9.29")));
    }

    private CleaningRule rule(String type) {
        CleaningRule rule = new CleaningRule();
        rule.setFieldName("area");
        rule.setRuleType(type);
        rule.setActive(true);
        rule.setConfigJson("{\"unit\":\"sqft\"}");
        return rule;
    }
}
