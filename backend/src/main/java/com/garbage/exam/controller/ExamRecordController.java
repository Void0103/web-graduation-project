package com.garbage.exam.controller;

import com.garbage.exam.entity.ExamRecord;
import com.garbage.exam.repository.ExamRecordRepository;
import com.garbage.exam.repository.ExamAnswerRepository;
import com.garbage.exam.service.ExamRecordService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.ExamRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam/record")
@RequiredArgsConstructor
public class ExamRecordController {
    
    private final ExamRecordRepository examRecordRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ExamRecordService examRecordService;
    private final JwtTokenProvider tokenProvider;
    
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyRecords(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        List<ExamRecordVO> records = examRecordService.getUserRecords(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", records);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/my/completed")
    public ResponseEntity<Map<String, Object>> getMyCompletedRecords(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        List<ExamRecordVO> records = examRecordService.getUserCompletedRecords(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", records);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{recordId}")
    public ResponseEntity<Map<String, Object>> getRecord(
            @PathVariable Long recordId,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        ExamRecordVO record = examRecordService.getRecordDetail(recordId, userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("record", record);
        data.put("answers", examAnswerRepository.findByRecordId(recordId));
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", data);
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{recordId}")
    public ResponseEntity<Map<String, Object>> deleteRecord(
            @PathVariable Long recordId,
            HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        String userRole = tokenProvider.getRoleFromToken(token);
        
        examRecordService.deleteRecord(recordId, userId, userRole);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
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

