package com.ezvoca.server.repository;

import com.ezvoca.server.entity.Card;
import com.ezvoca.server.entity.User;
import com.ezvoca.server.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    Optional<Card> findByUserAndWord(User user, Word word);
    
    List<Card> findByUser(User user);
    
    List<Card> findByUserAndStatus(User user, Card.CardStatus status);
    
    @Query("SELECT c FROM Card c WHERE c.user = :user AND c.nextDueAt <= :now ORDER BY c.nextDueAt ASC")
    List<Card> findDueCards(@Param("user") User user, @Param("now") LocalDateTime now);
    
    @Query("SELECT c FROM Card c WHERE c.user = :user AND c.status = :status AND c.nextDueAt <= :now ORDER BY c.nextDueAt ASC")
    List<Card> findDueCardsByStatus(@Param("user") User user, @Param("status") Card.CardStatus status, @Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(c) FROM Card c WHERE c.user = :user AND (:status IS NULL OR c.status = :status)")
    long countByUserAndStatus(@Param("user") User user, @Param("status") Card.CardStatus status);
    
    @Query("SELECT COUNT(c) FROM Card c WHERE c.user = :user AND c.nextDueAt <= :now")
    long countDueCards(@Param("user") User user, @Param("now") LocalDateTime now);
    
    @Query("SELECT c FROM Card c WHERE c.user = :user AND c.status = 'LEECH'")
    List<Card> findLeechCards(@Param("user") User user);
    
    boolean existsByUserAndWord(User user, Word word);
}