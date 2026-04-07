package com.citybus.repository;

import com.citybus.entity.StopSearchIndex;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StopSearchIndexRepository extends JpaRepository<StopSearchIndex, Long> {
    List<StopSearchIndex> findBySearchTokenContainingIgnoreCase(String term);
}
