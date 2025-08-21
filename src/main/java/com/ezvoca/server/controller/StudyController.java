package com.ezvoca.server.controller;

import com.ezvoca.server.entity.*;
import com.ezvoca.server.repository.*;
import com.ezvoca.server.security.UserPrincipal;
import com.ezvoca.server.service.SpacedRepetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class StudyController {
    
    @Autowired
    private DailySetRepository dailySetRepository;
    
    @Autowired
    private CardRepository cardRepository;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private WordRepository wordRepository;
    
    @Autowired
    private SpacedRepetitionService spacedRepetitionService;
    
    @GetMapping("/daily-sets")
    public ResponseEntity<?> getTodayDailySet(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        try {
            Optional<DailySet> todaySetOpt = dailySetRepository.findTodaySet();
            
            if (todaySetOpt.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                    "dailySet", null,
                    "message", "No daily set available for today"
                ));
            }
            
            DailySet dailySet = todaySetOpt.get();
            User user = userRepository.findById(userPrincipal.getId()).orElse(null);
            
            // Get words in the daily set
            List<Map<String, Object>> words = dailySet.getDailySetWords().stream().map(dsw -> {
                Word word = dsw.getWord();
                Map<String, Object> wordMap = new HashMap<>();
                wordMap.put("id", word.getId());
                wordMap.put("word", word.getWord());
                wordMap.put("pronunciation", word.getPronunciation());
                wordMap.put("partOfSpeech", word.getPartOfSpeech());
                wordMap.put("definition", word.getDefinition());
                wordMap.put("difficultyLevel", word.getDifficultyLevel());
                wordMap.put("orderIndex", dsw.getOrderIndex());
                
                // Check if user has a card for this word
                Optional<Card> cardOpt = cardRepository.findByUserAndWord(user, word);
                if (cardOpt.isPresent()) {
                    Card card = cardOpt.get();
                    wordMap.put("cardStatus", card.getStatus().toString());
                    wordMap.put("isDue", card.isDue());
                } else {
                    wordMap.put("cardStatus", "NEW");
                    wordMap.put("isDue", true);
                }
                
                return wordMap;
            }).toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("dailySet", Map.of(
                "id", dailySet.getId(),
                "name", dailySet.getName(),
                "description", dailySet.getDescription(),
                "targetDate", dailySet.getTargetDate(),
                "difficultyLevel", dailySet.getDifficultyLevel(),
                "wordCount", dailySet.getWordCount(),
                "words", words
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch daily set: " + e.getMessage()));
        }
    }
    
    @PostMapping("/reviews")
    public ResponseEntity<?> submitReview(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> reviewData) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        try {
            Long wordId = Long.valueOf(reviewData.get("wordId").toString());
            Integer rating = Integer.valueOf(reviewData.get("rating").toString());
            Integer responseTimeMs = reviewData.containsKey("responseTimeMs") ? 
                Integer.valueOf(reviewData.get("responseTimeMs").toString()) : null;
            
            User user = userRepository.findById(userPrincipal.getId()).orElse(null);
            Word word = wordRepository.findById(wordId).orElse(null);
            
            if (user == null || word == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid user or word"));
            }
            
            // Find or create card
            Card card = cardRepository.findByUserAndWord(user, word)
                .orElseGet(() -> {
                    Card newCard = new Card(user, word);
                    return cardRepository.save(newCard);
                });
            
            // Apply spaced repetition algorithm
            Card updatedCard = spacedRepetitionService.updateCard(card, rating);
            cardRepository.save(updatedCard);
            
            // Create review record
            Review review = new Review(card, user, rating, responseTimeMs);
            review.setPreviousEaseFactor(card.getEaseFactor());
            review.setNewEaseFactor(updatedCard.getEaseFactor());
            review.setPreviousInterval(card.getIntervalDays());
            review.setNewInterval(updatedCard.getIntervalDays());
            reviewRepository.save(review);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("card", Map.of(
                "id", updatedCard.getId(),
                "status", updatedCard.getStatus().toString(),
                "easeFactor", updatedCard.getEaseFactor(),
                "intervalDays", updatedCard.getIntervalDays(),
                "repetitions", updatedCard.getRepetitions(),
                "nextDueAt", updatedCard.getNextDueAt()
            ));
            response.put("review", Map.of(
                "id", review.getId(),
                "rating", review.getRating(),
                "reviewedAt", review.getReviewedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to submit review: " + e.getMessage()));
        }
    }
    
    @PostMapping("/leech/{wordId}")
    public ResponseEntity<?> markAsLeech(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long wordId) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        try {
            User user = userRepository.findById(userPrincipal.getId()).orElse(null);
            Word word = wordRepository.findById(wordId).orElse(null);
            
            if (user == null || word == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Invalid user or word"));
            }
            
            Optional<Card> cardOpt = cardRepository.findByUserAndWord(user, word);
            if (cardOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Card not found"));
            }
            
            Card card = cardOpt.get();
            card.markAsLeech();
            cardRepository.save(card);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("card", Map.of(
                "id", card.getId(),
                "status", card.getStatus().toString(),
                "wordId", word.getId(),
                "word", word.getWord()
            ));
            response.put("message", "Card marked as leech");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to mark as leech: " + e.getMessage()));
        }
    }
    
    @GetMapping("/me/counters")
    public ResponseEntity<?> getUserCounters(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) List<String> exclude) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        try {
            User user = userRepository.findById(userPrincipal.getId()).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
            }
            
            Map<String, Object> counters = new HashMap<>();
            
            // Total cards
            if (exclude == null || !exclude.contains("totalCards")) {
                counters.put("totalCards", cardRepository.countByUserAndStatus(user, null));
            }
            
            // New cards
            if (exclude == null || !exclude.contains("newCards")) {
                counters.put("newCards", cardRepository.countByUserAndStatus(user, Card.CardStatus.NEW));
            }
            
            // Learning cards
            if (exclude == null || !exclude.contains("learningCards")) {
                counters.put("learningCards", cardRepository.countByUserAndStatus(user, Card.CardStatus.LEARNING));
            }
            
            // Review cards
            if (exclude == null || !exclude.contains("reviewCards")) {
                counters.put("reviewCards", cardRepository.countByUserAndStatus(user, Card.CardStatus.REVIEW));
            }
            
            // Leech cards
            if (exclude == null || !exclude.contains("leechCards")) {
                counters.put("leechCards", cardRepository.countByUserAndStatus(user, Card.CardStatus.LEECH));
            }
            
            // Due cards
            if (exclude == null || !exclude.contains("dueCards")) {
                counters.put("dueCards", cardRepository.countDueCards(user, LocalDateTime.now()));
            }
            
            // Reviews today
            if (exclude == null || !exclude.contains("reviewsToday")) {
                LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
                counters.put("reviewsToday", reviewRepository.countReviewsSince(user, startOfDay));
            }
            
            // Correct reviews
            if (exclude == null || !exclude.contains("correctReviews")) {
                counters.put("correctReviews", reviewRepository.countCorrectReviews(user));
            }
            
            // Incorrect reviews
            if (exclude == null || !exclude.contains("incorrectReviews")) {
                counters.put("incorrectReviews", reviewRepository.countIncorrectReviews(user));
            }
            
            // Average rating
            if (exclude == null || !exclude.contains("averageRating")) {
                Double avgRating = reviewRepository.getAverageRating(user);
                counters.put("averageRating", avgRating != null ? avgRating : 0.0);
            }
            
            return ResponseEntity.ok(Map.of("counters", counters));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch counters: " + e.getMessage()));
        }
    }
}