package com.garbage.exam.controller;

import com.garbage.exam.service.WrongQuestionService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.QuestionVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wrong-question")
@RequiredArgsConstructor
public class WrongQuestionController {
    
    private final WrongQuestionService wrongQuestionService;
    private final JwtTokenProvider tokenProvider;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getWrongQuestions(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        List<QuestionVO> questions = wrongQuestionService.getWrongQuestions(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", questions);
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{questionId}")
    public ResponseEntity<Map<String, Object>> removeWrongQuestion(
            @PathVariable Long questionId,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        wrongQuestionService.removeWrongQuestion(userId, questionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "已从错题本移除");
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearWrongQuestions(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        wrongQuestionService.clearWrongQuestions(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "错题本已清空");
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

