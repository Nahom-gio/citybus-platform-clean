package com.citybus.repository;

import com.citybus.entity.BusStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BusStopRepository extends JpaRepository<BusStop, Long> {
    @Query("SELECT s FROM BusStop s WHERE LOWER(s.displayName) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.normalizedName) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(COALESCE(s.keywordAliases, '')) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(COALESCE(s.pinyinFull, '')) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(COALESCE(s.pinyinInitials, '')) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<BusStop> searchStops(@Param("query") String query);
}
