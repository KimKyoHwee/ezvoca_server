package com.ezvoca.server.repository;

import com.ezvoca.server.entity.Synonym;
import com.ezvoca.server.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SynonymRepository extends JpaRepository<Synonym, Long> {
    
    List<Synonym> findByWord(Word word);
    
    @Query("SELECT s FROM Synonym s WHERE s.word = :word ORDER BY s.id ASC")
    List<Synonym> findByWordOrderById(@Param("word") Word word);
    
    @Query("SELECT s FROM Synonym s WHERE s.synonym LIKE %:keyword%")
    List<Synonym> findBySynonymContaining(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(s) FROM Synonym s WHERE s.word = :word")
    long countByWord(@Param("word") Word word);
    
    boolean existsByWordAndSynonym(Word word, String synonym);
}