package com.ezvoca.server.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "words")
public class Word {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String word;
    
    private String pronunciation;
    
    @Column(name = "part_of_speech")
    private String partOfSpeech;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String definition;
    
    @Column(name = "difficulty_level")
    private Integer difficultyLevel = 1;
    
    @Column(name = "frequency_rank")
    private Integer frequencyRank;
    
    @Column(name = "audio_url", columnDefinition = "TEXT")
    private String audioUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Example> examples = new ArrayList<>();
    
    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Synonym> synonyms = new ArrayList<>();
    
    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Card> cards = new ArrayList<>();
    
    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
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
    public Word() {}
    
    public Word(String word, String definition) {
        this.word = word;
        this.definition = definition;
    }
    
    public Word(String word, String pronunciation, String partOfSpeech, String definition, Integer difficultyLevel) {
        this.word = word;
        this.pronunciation = pronunciation;
        this.partOfSpeech = partOfSpeech;
        this.definition = definition;
        this.difficultyLevel = difficultyLevel;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getWord() {
        return word;
    }
    
    public void setWord(String word) {
        this.word = word;
    }
    
    public String getPronunciation() {
        return pronunciation;
    }
    
    public void setPronunciation(String pronunciation) {
        this.pronunciation = pronunciation;
    }
    
    public String getPartOfSpeech() {
        return partOfSpeech;
    }
    
    public void setPartOfSpeech(String partOfSpeech) {
        this.partOfSpeech = partOfSpeech;
    }
    
    public String getDefinition() {
        return definition;
    }
    
    public void setDefinition(String definition) {
        this.definition = definition;
    }
    
    public Integer getDifficultyLevel() {
        return difficultyLevel;
    }
    
    public void setDifficultyLevel(Integer difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }
    
    public Integer getFrequencyRank() {
        return frequencyRank;
    }
    
    public void setFrequencyRank(Integer frequencyRank) {
        this.frequencyRank = frequencyRank;
    }
    
    public String getAudioUrl() {
        return audioUrl;
    }
    
    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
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
    
    public List<Example> getExamples() {
        return examples;
    }
    
    public void setExamples(List<Example> examples) {
        this.examples = examples;
    }
    
    public List<Synonym> getSynonyms() {
        return synonyms;
    }
    
    public void setSynonyms(List<Synonym> synonyms) {
        this.synonyms = synonyms;
    }
    
    public List<Card> getCards() {
        return cards;
    }
    
    public void setCards(List<Card> cards) {
        this.cards = cards;
    }
    
    public List<DailySetWord> getDailySetWords() {
        return dailySetWords;
    }
    
    public void setDailySetWords(List<DailySetWord> dailySetWords) {
        this.dailySetWords = dailySetWords;
    }
    
    // Helper methods
    public void addExample(Example example) {
        examples.add(example);
        example.setWord(this);
    }
    
    public void removeExample(Example example) {
        examples.remove(example);
        example.setWord(null);
    }
    
    public void addSynonym(Synonym synonym) {
        synonyms.add(synonym);
        synonym.setWord(this);
    }
    
    public void removeSynonym(Synonym synonym) {
        synonyms.remove(synonym);
        synonym.setWord(null);
    }
}