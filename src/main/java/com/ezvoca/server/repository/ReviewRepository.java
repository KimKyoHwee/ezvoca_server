package com.ezvoca.server.repository;

import com.ezvoca.server.entity.Card;
import com.ezvoca.server.entity.Review;
import com.ezvoca.server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByCard(Card card);
    
    List<Review> findByUser(User user);
    
    List<Review> findByUserOrderByReviewedAtDesc(User user);
    
    @Query("SELECT r FROM Review r WHERE r.user = :user AND r.reviewedAt >= :startDate AND r.reviewedAt < :endDate")
    List<Review> findByUserAndDateRange(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.user = :user AND r.rating >= 3")
    long countCorrectReviews(@Param("user") User user);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.user = :user AND r.rating < 3")
    long countIncorrectReviews(@Param("user") User user);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.user = :user AND r.reviewedAt >= :startDate")
    long countReviewsSince(@Param("user") User user, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT AVG(CAST(r.rating AS double)) FROM Review r WHERE r.user = :user")
    Double getAverageRating(@Param("user") User user);
    
    @Query("SELECT r FROM Review r WHERE r.card = :card ORDER BY r.reviewedAt DESC")
    List<Review> findByCardOrderByReviewedAtDesc(@Param("card") Card card);
}