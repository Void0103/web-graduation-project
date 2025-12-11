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
@RequestMapping("/exam")
@RequiredArgsConstructor
public class PaperController {
    
    private final ExamPaperRepository examPaperRepository;
    
    /**
     * 获取已发布的试卷列表（供考生选择）
     */
    @GetMapping("/papers")
    public ResponseEntity<Map<String, Object>> getPublishedPapers() {
        List<ExamPaper> papers = examPaperRepository.findByStatusOrderByCreatedTimeDesc(1);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", papers);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取试卷基本信息（用于选择页面显示）
     */
    @GetMapping("/paper/{paperId}")
    public ResponseEntity<Map<String, Object>> getPaperInfo(@PathVariable Long paperId) {
        ExamPaper paper = examPaperRepository.findById(paperId)
            .orElse(null);
        
        if (paper == null || paper.getStatus() != 1) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 404);
            result.put("message", "试卷不存在或未发布");
            result.put("data", null);
            return ResponseEntity.status(404).body(result);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", paper);
        return ResponseEntity.ok(result);
    }
}

