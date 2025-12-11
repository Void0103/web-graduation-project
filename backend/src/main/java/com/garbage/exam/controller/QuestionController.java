package com.garbage.exam.controller;

import com.garbage.exam.entity.Question;
import com.garbage.exam.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
public class QuestionController {
    
    private final QuestionRepository questionRepository;
    
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getQuestions(
            @RequestParam(required = false) Integer difficulty) {
        List<Question> questions;
        
        if (difficulty != null) {
            questions = questionRepository.findByDifficultyAndStatus(difficulty, 1);
        } else {
            questions = questionRepository.findAll();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", questions);
        return ResponseEntity.ok(result);
    }
}

