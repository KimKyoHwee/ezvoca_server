package com.ezvoca.server.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private Integer rating; // 1=again, 2=hard, 3=good, 4=easy
    
    @Column(name = "response_time_ms")
    private Integer responseTimeMs;
    
    @Column(name = "previous_ease_factor", precision = 4, scale = 2)
    private BigDecimal previousEaseFactor;
    
    @Column(name = "new_ease_factor", precision = 4, scale = 2)
    private BigDecimal newEaseFactor;
    
    @Column(name = "previous_interval")
    private Integer previousInterval;
    
    @Column(name = "new_interval")
    private Integer newInterval;
    
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
    
    @PrePersist
    protected void onCreate() {
        reviewedAt = LocalDateTime.now();
    }
    
    // Rating constants for SM-2 algorithm
    public static final int RATING_AGAIN = 1;
    public static final int RATING_HARD = 2;
    public static final int RATING_GOOD = 3;
    public static final int RATING_EASY = 4;
    
    // Constructors
    public Review() {}
    
    public Review(Card card, User user, Integer rating) {
        this.card = card;
        this.user = user;
        this.rating = rating;
    }
    
    public Review(Card card, User user, Integer rating, Integer responseTimeMs) {
        this.card = card;
        this.user = user;
        this.rating = rating;
        this.responseTimeMs = responseTimeMs;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Card getCard() {
        return card;
    }
    
    public void setCard(Card card) {
        this.card = card;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Integer getRating() {
        return rating;
    }
    
    public void setRating(Integer rating) {
        this.rating = rating;
    }
    
    public Integer getResponseTimeMs() {
        return responseTimeMs;
    }
    
    public void setResponseTimeMs(Integer responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }
    
    public BigDecimal getPreviousEaseFactor() {
        return previousEaseFactor;
    }
    
    public void setPreviousEaseFactor(BigDecimal previousEaseFactor) {
        this.previousEaseFactor = previousEaseFactor;
    }
    
    public BigDecimal getNewEaseFactor() {
        return newEaseFactor;
    }
    
    public void setNewEaseFactor(BigDecimal newEaseFactor) {
        this.newEaseFactor = newEaseFactor;
    }
    
    public Integer getPreviousInterval() {
        return previousInterval;
    }
    
    public void setPreviousInterval(Integer previousInterval) {
        this.previousInterval = previousInterval;
    }
    
    public Integer getNewInterval() {
        return newInterval;
    }
    
    public void setNewInterval(Integer newInterval) {
        this.newInterval = newInterval;
    }
    
    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
    
    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
    
    // Helper methods
    public boolean isCorrect() {
        return rating >= RATING_GOOD;
    }
    
    public boolean isIncorrect() {
        return rating < RATING_GOOD;
    }
    
    public String getRatingDescription() {
        return switch (rating) {
            case RATING_AGAIN -> "Again";
            case RATING_HARD -> "Hard";
            case RATING_GOOD -> "Good";
            case RATING_EASY -> "Easy";
            default -> "Unknown";
        };
    }
}