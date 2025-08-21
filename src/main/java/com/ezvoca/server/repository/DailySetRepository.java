package com.ezvoca.server.repository;

import com.ezvoca.server.entity.DailySet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailySetRepository extends JpaRepository<DailySet, Long> {
    
    Optional<DailySet> findByTargetDate(LocalDate targetDate);
    
    List<DailySet> findByTargetDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<DailySet> findByIsActiveTrue();
    
    @Query("SELECT ds FROM DailySet ds WHERE ds.targetDate = CURRENT_DATE AND ds.isActive = true")
    Optional<DailySet> findTodaySet();
    
    @Query("SELECT ds FROM DailySet ds WHERE ds.targetDate >= CURRENT_DATE AND ds.isActive = true ORDER BY ds.targetDate ASC")
    List<DailySet> findUpcomingSets();
    
    @Query("SELECT ds FROM DailySet ds WHERE ds.targetDate < CURRENT_DATE ORDER BY ds.targetDate DESC")
    List<DailySet> findPastSets();
    
    @Query("SELECT ds FROM DailySet ds WHERE ds.difficultyLevel = :level AND ds.isActive = true")
    List<DailySet> findByDifficultyLevel(@Param("level") Integer difficultyLevel);
}