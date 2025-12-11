package com.garbage.exam.controller;

import com.garbage.exam.entity.ExamPaper;
import com.garbage.exam.repository.ExamPaperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam/paper")
@RequiredArgsConstructor
public class ExamPaperController {
    
    private final ExamPaperRepository examPaperRepository;
    
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getPublishedPapers() {
        List<ExamPaper> papers = examPaperRepository.findByStatusOrderByCreatedTimeDesc(1);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", papers);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPaper(@PathVariable Long id) {
        ExamPaper paper = examPaperRepository.findById(id)
            .orElse(null);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", paper);
        return ResponseEntity.ok(result);
    }
}

