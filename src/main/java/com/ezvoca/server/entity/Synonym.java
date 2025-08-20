package com.ezvoca.server.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "synonyms", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"word_id", "synonym"}))
public class Synonym {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;
    
    @Column(nullable = false)
    private String synonym;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public Synonym() {}
    
    public Synonym(String synonym) {
        this.synonym = synonym;
    }
    
    public Synonym(Word word, String synonym) {
        this.word = word;
        this.synonym = synonym;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Word getWord() {
        return word;
    }
    
    public void setWord(Word word) {
        this.word = word;
    }
    
    public String getSynonym() {
        return synonym;
    }
    
    public void setSynonym(String synonym) {
        this.synonym = synonym;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}