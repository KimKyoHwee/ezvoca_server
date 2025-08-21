package com.ezvoca.server.repository;

import com.ezvoca.server.entity.DailySet;
import com.ezvoca.server.entity.DailySetWord;
import com.ezvoca.server.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DailySetWordRepository extends JpaRepository<DailySetWord, Long> {
    
    List<DailySetWord> findByDailySet(DailySet dailySet);
    
    List<DailySetWord> findByWord(Word word);
    
    Optional<DailySetWord> findByDailySetAndWord(DailySet dailySet, Word word);
    
    @Query("SELECT dsw FROM DailySetWord dsw WHERE dsw.dailySet = :dailySet ORDER BY dsw.orderIndex ASC")
    List<DailySetWord> findByDailySetOrderByOrderIndex(@Param("dailySet") DailySet dailySet);
    
    @Query("SELECT COUNT(dsw) FROM DailySetWord dsw WHERE dsw.dailySet = :dailySet")
    long countByDailySet(@Param("dailySet") DailySet dailySet);
    
    boolean existsByDailySetAndWord(DailySet dailySet, Word word);
    
    void deleteByDailySetAndWord(DailySet dailySet, Word word);
}