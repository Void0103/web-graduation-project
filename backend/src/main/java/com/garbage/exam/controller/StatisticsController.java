package com.garbage.exam.controller;

import com.garbage.exam.service.StatisticsService;
import com.garbage.exam.utils.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    private final JwtTokenProvider tokenProvider;
    
    @GetMapping("/overall")
    public ResponseEntity<Map<String, Object>> getOverallStatistics() {
        Map<String, Object> stats = statisticsService.getOverallStatistics();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/paper/{paperId}")
    public ResponseEntity<Map<String, Object>> getPaperStatistics(@PathVariable Long paperId) {
        Map<String, Object> stats = statisticsService.getPaperStatistics(paperId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserStatistics(@PathVariable Long userId) {
        Map<String, Object> stats = statisticsService.getUserStatistics(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyStatistics(HttpServletRequest request) {
        String token = extractToken(request);
        Long userId = tokenProvider.getUserIdFromToken(token);
        
        Map<String, Object> stats = statisticsService.getUserStatistics(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/daily")
    public ResponseEntity<Map<String, Object>> getDailyStatistics() {
        Map<String, Object> stats = statisticsService.getDailyStatistics();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/score-distribution")
    public ResponseEntity<Map<String, Object>> getScoreDistribution() {
        Map<String, Object> stats = statisticsService.getScoreDistribution();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/papers")
    public ResponseEntity<Map<String, Object>> getPaperStatisticsList() {
        List<Map<String, Object>> stats = statisticsService.getPaperStatisticsList();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUserStatisticsList() {
        List<Map<String, Object>> stats = statisticsService.getUserStatisticsList();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取成功");
        result.put("data", stats);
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

