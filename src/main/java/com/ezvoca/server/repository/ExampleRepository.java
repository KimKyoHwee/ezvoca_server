package com.ezvoca.server.repository;

import com.ezvoca.server.entity.Example;
import com.ezvoca.server.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExampleRepository extends JpaRepository<Example, Long> {
    
    List<Example> findByWord(Word word);
    
    @Query("SELECT e FROM Example e WHERE e.word = :word ORDER BY e.id ASC")
    List<Example> findByWordOrderById(@Param("word") Word word);
    
    @Query("SELECT e FROM Example e WHERE e.sentence LIKE %:keyword% OR e.translation LIKE %:keyword%")
    List<Example> findByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(e) FROM Example e WHERE e.word = :word")
    long countByWord(@Param("word") Word word);
    
    @Query("SELECT e FROM Example e WHERE e.source = :source")
    List<Example> findBySource(@Param("source") String source);
}