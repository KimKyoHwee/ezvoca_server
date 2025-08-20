package com.ezvoca.server.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_sets")
public class DailySet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;
    
    @Column(name = "difficulty_level")
    private Integer difficultyLevel = 1;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @OneToMany(mappedBy = "dailySet", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")
    private List<DailySetWord> dailySetWords = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public DailySet() {}
    
    public DailySet(String name, LocalDate targetDate) {
        this.name = name;
        this.targetDate = targetDate;
    }
    
    public DailySet(String name, String description, LocalDate targetDate, Integer difficultyLevel) {
        this.name = name;
        this.description = description;
        this.targetDate = targetDate;
        this.difficultyLevel = difficultyLevel;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
    
    public Integer getDifficultyLevel() {
        return difficultyLevel;
    }
    
    public void setDifficultyLevel(Integer difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<DailySetWord> getDailySetWords() {
        return dailySetWords;
    }
    
    public void setDailySetWords(List<DailySetWord> dailySetWords) {
        this.dailySetWords = dailySetWords;
    }
    
    // Helper methods
    public void addWord(Word word, Integer orderIndex) {
        DailySetWord dailySetWord = new DailySetWord(this, word, orderIndex);
        dailySetWords.add(dailySetWord);
    }
    
    public void removeWord(Word word) {
        dailySetWords.removeIf(dsw -> dsw.getWord().equals(word));
    }
    
    public boolean isToday() {
        return targetDate.equals(LocalDate.now());
    }
    
    public boolean isPast() {
        return targetDate.isBefore(LocalDate.now());
    }
    
    public boolean isFuture() {
        return targetDate.isAfter(LocalDate.now());
    }
    
    public int getWordCount() {
        return dailySetWords.size();
    }
    
    public List<Word> getWords() {
        return dailySetWords.stream()
                .map(DailySetWord::getWord)
                .toList();
    }
}