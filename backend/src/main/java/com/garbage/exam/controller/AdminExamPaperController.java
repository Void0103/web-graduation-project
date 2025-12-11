package com.garbage.exam.controller;

import com.garbage.exam.dto.ExamPaperDTO;
import com.garbage.exam.entity.ExamPaper;
import com.garbage.exam.service.ExamPaperService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.ExamPaperDetailVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/paper")
@RequiredArgsConstructor
public class AdminExamPaperController {
    
    private final ExamPaperService examPaperService;
    private final JwtTokenProvider tokenProvider;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPaper(
            @Valid @RequestBody ExamPaperDTO dto,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        ExamPaper paper = examPaperService.createPaper(dto, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "试卷创建成功");
        result.put("data", paper);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePaper(
            @PathVariable Long id,
            @Valid @RequestBody ExamPaperDTO dto,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        ExamPaper paper = examPaperService.updatePaper(id, dto, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "试卷更新成功");
        result.put("data", paper);
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePaper(
            @PathVariable Long id,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        examPaperService.deletePaper(id, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "试卷删除成功");
        return ResponseEntity.ok(result);
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPapers() {
        List<ExamPaper> papers = examPaperService.getAllPapers();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", papers);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPaper(@PathVariable Long id) {
        ExamPaperDetailVO paper = examPaperService.getPaperDetailById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", paper);
        return ResponseEntity.ok(result);
    }
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("未找到认证令牌");
    }
}

