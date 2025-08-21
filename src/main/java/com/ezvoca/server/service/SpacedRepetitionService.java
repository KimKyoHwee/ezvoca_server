package com.ezvoca.server.service;

import com.ezvoca.server.entity.Card;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class SpacedRepetitionService {
    
    // SM-2 Algorithm constants
    private static final BigDecimal MIN_EASE_FACTOR = new BigDecimal("1.30");
    private static final BigDecimal INITIAL_EASE_FACTOR = new BigDecimal("2.50");
    private static final int LEECH_THRESHOLD = 8; // Mark as leech after 8 consecutive failures
    
    public Card updateCard(Card card, int rating) {
        // Validate rating (1=again, 2=hard, 3=good, 4=easy)
        if (rating < 1 || rating > 4) {
            throw new IllegalArgumentException("Rating must be between 1 and 4");
        }
        
        Card updatedCard = new Card();
        copyCardProperties(card, updatedCard);
        
        // Apply SM-2 algorithm
        if (rating < 3) {
            // Incorrect answer (Again or Hard)
            handleIncorrectAnswer(updatedCard, rating);
        } else {
            // Correct answer (Good or Easy)
            handleCorrectAnswer(updatedCard, rating);
        }
        
        // Update next due time
        updateNextDueTime(updatedCard);
        
        // Check for leech status
        checkLeechStatus(updatedCard);
        
        return updatedCard;
    }
    
    private void copyCardProperties(Card source, Card target) {
        target.setId(source.getId());
        target.setUser(source.getUser());
        target.setWord(source.getWord());
        target.setStatus(source.getStatus());
        target.setEaseFactor(source.getEaseFactor());
        target.setIntervalDays(source.getIntervalDays());
        target.setRepetitions(source.getRepetitions());
        target.setNextDueAt(source.getNextDueAt());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(LocalDateTime.now());
        target.setReviews(source.getReviews());
    }
    
    private void handleIncorrectAnswer(Card card, int rating) {
        // Reset repetitions
        card.setRepetitions(0);
        
        // Reduce ease factor
        BigDecimal easeFactor = card.getEaseFactor();
        if (rating == 1) { // Again
            easeFactor = easeFactor.subtract(new BigDecimal("0.20"));
            card.setIntervalDays(1); // Review again soon
            card.setStatus(Card.CardStatus.LEARNING);
        } else { // Hard (rating == 2)
            easeFactor = easeFactor.subtract(new BigDecimal("0.15"));
            card.setIntervalDays(Math.max(1, (int)(card.getIntervalDays() * 0.5))); // Reduce interval
            card.setStatus(Card.CardStatus.LEARNING);
        }
        
        // Ensure ease factor doesn't go below minimum
        if (easeFactor.compareTo(MIN_EASE_FACTOR) < 0) {
            easeFactor = MIN_EASE_FACTOR;
        }
        
        card.setEaseFactor(easeFactor);
    }
    
    private void handleCorrectAnswer(Card card, int rating) {
        int repetitions = card.getRepetitions();
        int intervalDays = card.getIntervalDays();
        BigDecimal easeFactor = card.getEaseFactor();
        
        if (repetitions == 0) {
            // First time correct
            intervalDays = 1;
            card.setStatus(Card.CardStatus.LEARNING);
        } else if (repetitions == 1) {
            // Second time correct
            intervalDays = 6;
            card.setStatus(Card.CardStatus.REVIEW);
        } else {
            // Subsequent correct answers
            intervalDays = (int) Math.ceil(intervalDays * easeFactor.doubleValue());
            card.setStatus(Card.CardStatus.REVIEW);
        }
        
        // Update ease factor based on rating
        if (rating == 3) { // Good
            // Ease factor stays the same
        } else if (rating == 4) { // Easy
            easeFactor = easeFactor.add(new BigDecimal("0.15"));
            // Bonus interval for easy rating
            intervalDays = (int) Math.ceil(intervalDays * 1.3);
        }
        
        card.setRepetitions(repetitions + 1);
        card.setIntervalDays(intervalDays);
        card.setEaseFactor(easeFactor.setScale(2, RoundingMode.HALF_UP));
    }
    
    private void updateNextDueTime(Card card) {
        LocalDateTime nextDue = LocalDateTime.now().plusDays(card.getIntervalDays());
        card.setNextDueAt(nextDue);
    }
    
    private void checkLeechStatus(Card card) {
        // Count recent incorrect reviews to determine leech status
        // This is a simplified approach - in a full implementation,
        // you would query the review history
        
        // For now, mark as leech if ease factor is very low and status is learning
        if (card.getEaseFactor().compareTo(new BigDecimal("1.50")) < 0 
            && card.getStatus() == Card.CardStatus.LEARNING
            && card.getRepetitions() == 0) {
            // This indicates multiple recent failures
            card.setStatus(Card.CardStatus.LEECH);
        }
    }
    
    public boolean isDue(Card card) {
        return card.getNextDueAt() != null && 
               LocalDateTime.now().isAfter(card.getNextDueAt());
    }
    
    public int getDaysUntilDue(Card card) {
        if (card.getNextDueAt() == null) {
            return 0;
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueDate = card.getNextDueAt();
        
        if (now.isAfter(dueDate)) {
            return 0; // Overdue
        }
        
        return (int) java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), dueDate.toLocalDate());
    }
    
    public Card resetCard(Card card) {
        // Reset card to initial state
        card.setStatus(Card.CardStatus.NEW);
        card.setEaseFactor(INITIAL_EASE_FACTOR);
        card.setIntervalDays(1);
        card.setRepetitions(0);
        card.setNextDueAt(LocalDateTime.now());
        
        return card;
    }
}