package com.garbage.exam.controller;

import com.garbage.exam.dto.AnswerDTO;
import com.garbage.exam.service.ExamService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.ExamPaperVO;
import com.garbage.exam.vo.ExamResultVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam")
@RequiredArgsConstructor
public class ExamController {
    
    private final ExamService examService;
    private final JwtTokenProvider tokenProvider;
    
    @PostMapping("/start/{paperId}")
    public ResponseEntity<Map<String, Object>> startExam(
            @PathVariable Long paperId,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        ExamPaperVO paperVO = examService.startExam(paperId, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "考试开始");
        result.put("data", paperVO);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/continue/{recordId}")
    public ResponseEntity<Map<String, Object>> continueExam(@PathVariable Long recordId) {
        ExamPaperVO paperVO = examService.continueExam(recordId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "继续考试");
        result.put("data", paperVO);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/submit/{recordId}")
    public ResponseEntity<Map<String, Object>> submitExam(
            @PathVariable Long recordId,
            @RequestBody List<AnswerDTO> answers) {
        ExamResultVO resultVO = examService.submitExam(recordId, answers);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "交卷成功");
        result.put("data", resultVO);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/result/{recordId}")
    public ResponseEntity<Map<String, Object>> getExamResult(
            @PathVariable Long recordId,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);

        ExamResultVO resultVO = examService.getExamResult(recordId, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "查询成功");
        result.put("data", resultVO);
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

