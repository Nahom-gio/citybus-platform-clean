package com.citybus.repository;

import com.citybus.entity.FieldDictionary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FieldDictionaryRepository extends JpaRepository<FieldDictionary, Long> {
    List<FieldDictionary> findByCategory(String category);
}
