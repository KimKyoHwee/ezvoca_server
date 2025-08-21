package com.ezvoca.server.repository;

import com.ezvoca.server.entity.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {
    
    Optional<Word> findByWord(String word);
    
    boolean existsByWord(String word);
    
    List<Word> findByDifficultyLevel(Integer difficultyLevel);
    
    @Query("SELECT w FROM Word w WHERE w.difficultyLevel = :level ORDER BY w.frequencyRank ASC")
    List<Word> findByDifficultyLevelOrderByFrequencyRank(@Param("level") Integer difficultyLevel);
    
    @Query("SELECT w FROM Word w WHERE w.word LIKE :keyword OR w.definition LIKE :keyword")
    List<Word> findByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT w FROM Word w WHERE w.difficultyLevel <= :maxLevel ORDER BY w.frequencyRank ASC")
    List<Word> findWordsForDifficulty(@Param("maxLevel") Integer maxLevel, Pageable pageable);
    
    @Query("SELECT COUNT(w) FROM Word w WHERE w.difficultyLevel = :level")
    long countByDifficultyLevel(@Param("level") Integer difficultyLevel);
}