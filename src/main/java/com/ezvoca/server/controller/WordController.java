package com.ezvoca.server.controller;

import com.ezvoca.server.entity.Word;
import com.ezvoca.server.repository.WordRepository;
import com.ezvoca.server.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/words")
public class WordController {
    
    @Autowired
    private WordRepository wordRepository;
    
    @GetMapping
    public ResponseEntity<?> getWords(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer difficultyLevel,
            @RequestParam(required = false) String keyword) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        try {
            List<Word> words;
            Pageable pageable = PageRequest.of(page, size);
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                words = wordRepository.findByKeyword("%" + keyword + "%");
            } else if (difficultyLevel != null) {
                words = wordRepository.findByDifficultyLevelOrderByFrequencyRank(difficultyLevel);
            } else {
                words = wordRepository.findAll(pageable).getContent();
            }
            
            // Convert to response format
            List<Map<String, Object>> wordList = words.stream().map(word -> {
                Map<String, Object> wordMap = new HashMap<>();
                wordMap.put("id", word.getId());
                wordMap.put("word", word.getWord());
                wordMap.put("pronunciation", word.getPronunciation());
                wordMap.put("partOfSpeech", word.getPartOfSpeech());
                wordMap.put("definition", word.getDefinition());
                wordMap.put("difficultyLevel", word.getDifficultyLevel());
                wordMap.put("frequencyRank", word.getFrequencyRank());
                wordMap.put("audioUrl", word.getAudioUrl());
                return wordMap;
            }).toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("words", wordList);
            response.put("page", page);
            response.put("size", size);
            response.put("total", wordRepository.count());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch words: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getWordById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        Optional<Word> wordOpt = wordRepository.findById(id);
        if (wordOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Word not found"));
        }
        
        Word word = wordOpt.get();
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", word.getId());
        response.put("word", word.getWord());
        response.put("pronunciation", word.getPronunciation());
        response.put("partOfSpeech", word.getPartOfSpeech());
        response.put("definition", word.getDefinition());
        response.put("difficultyLevel", word.getDifficultyLevel());
        response.put("frequencyRank", word.getFrequencyRank());
        response.put("audioUrl", word.getAudioUrl());
        
        // Include examples and synonyms
        List<Map<String, Object>> examples = word.getExamples().stream().map(example -> {
            Map<String, Object> exampleMap = new HashMap<>();
            exampleMap.put("id", example.getId());
            exampleMap.put("sentence", example.getSentence());
            exampleMap.put("translation", example.getTranslation());
            exampleMap.put("source", example.getSource());
            return exampleMap;
        }).toList();
        
        List<Map<String, Object>> synonyms = word.getSynonyms().stream().map(synonym -> {
            Map<String, Object> synonymMap = new HashMap<>();
            synonymMap.put("id", synonym.getId());
            synonymMap.put("synonym", synonym.getSynonym());
            return synonymMap;
        }).toList();
        
        response.put("examples", examples);
        response.put("synonyms", synonyms);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/audio")
    public ResponseEntity<?> getWordAudio(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        Optional<Word> wordOpt = wordRepository.findById(id);
        if (wordOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Word not found"));
        }
        
        Word word = wordOpt.get();
        
        // TODO: Implement S3 Presigned URL generation for audio files
        // For now, return the stored audio URL or generate a placeholder
        String audioUrl = word.getAudioUrl();
        if (audioUrl == null || audioUrl.isEmpty()) {
            // Generate TTS audio URL or return placeholder
            audioUrl = "/api/tts/generate/" + word.getWord();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("audioUrl", audioUrl);
        response.put("word", word.getWord());
        response.put("expiresIn", 3600); // 1 hour
        
        return ResponseEntity.ok(response);
    }
}