package com.garbage.exam.controller;

import com.garbage.exam.dto.QuestionDTO;
import com.garbage.exam.entity.Question;
import com.garbage.exam.service.QuestionService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.QuestionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/question")
@RequiredArgsConstructor
public class AdminQuestionController {
    
    private final QuestionService questionService;
    private final JwtTokenProvider tokenProvider;
    private final ObjectMapper objectMapper;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createQuestion(
            @Valid @RequestBody QuestionDTO dto,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            Long userId = tokenProvider.getUserIdFromToken(token);
            
            Question question = questionService.createQuestion(dto, userId);
            QuestionVO vo = convertToVO(question);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "题目创建成功");
            result.put("data", vo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "创建失败: " + e.getMessage());
            result.put("data", null);
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionDTO dto,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            Long userId = tokenProvider.getUserIdFromToken(token);
            
            System.out.println("更新题目 - ID: " + id + ", Status: " + dto.getStatus());
            
            Question question = questionService.updateQuestion(id, dto, userId);
            
            System.out.println("更新后题目状态: " + question.getStatus());
            
            QuestionVO vo = convertToVO(question);
            
            System.out.println("VO状态: " + vo.getStatus());
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "题目更新成功");
            result.put("data", vo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
            result.put("data", null);
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteQuestion(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            Long userId = tokenProvider.getUserIdFromToken(token);
            
            questionService.deleteQuestion(id, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "题目删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllQuestions() {
        try {
            List<Question> questions = questionService.getAllQuestions();
            
            System.out.println("获取题目列表，共 " + questions.size() + " 条");
            questions.forEach(q -> {
                System.out.println("题目ID: " + q.getId() + ", 状态: " + q.getStatus() + " (类型: " + q.getStatus().getClass().getName() + ")");
            });
            
            List<QuestionVO> vos = questions.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
            
            vos.forEach(vo -> {
                System.out.println("VO ID: " + vo.getId() + ", 状态: " + vo.getStatus() + " (类型: " + (vo.getStatus() != null ? vo.getStatus().getClass().getName() : "null") + ")");
            });
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", vos);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
            result.put("data", null);
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getQuestion(@PathVariable Long id) {
        try {
            Question question = questionService.getQuestionById(id);
            QuestionVO vo = convertToVO(question);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", vo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    private QuestionVO convertToVO(Question question) {
        QuestionVO vo = new QuestionVO();
        vo.setId(question.getId());
        vo.setContent(question.getContent());
        vo.setType(question.getType());
        vo.setAnswer(question.getAnswer());
        vo.setAnalysis(question.getAnalysis());
        vo.setDifficulty(question.getDifficulty());
        vo.setImageUrl(question.getImageUrl());
        vo.setSort(question.getSort());
        
        // 确保状态字段正确设置
        Integer status = question.getStatus();
        vo.setStatus(status);
        System.out.println("转换VO - 题目ID: " + question.getId() + ", 原始状态: " + status + ", VO状态: " + vo.getStatus());
        
        // 解析JSON选项
        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            try {
                // 清理JSON字符串
                String optionsJson = question.getOptions().trim();
                Map<String, String> options = objectMapper.readValue(
                    optionsJson,
                    new TypeReference<Map<String, String>>() {}
                );
                vo.setOptions(options);
                System.out.println("AdminController - 题目ID: " + question.getId() + ", 题型: " + question.getType() + ", 选项: " + options);
            } catch (Exception e) {
                System.err.println("AdminController - 解析选项失败 - 题目ID: " + question.getId() + ", 题型: " + question.getType());
                System.err.println("选项JSON: " + question.getOptions());
                System.err.println("错误: " + e.getMessage());
                e.printStackTrace();
                // 对于多选题和单选题，确保至少返回空Map而不是null
                if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE || 
                    question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                    vo.setOptions(new java.util.HashMap<>());
                }
            }
        } else {
            // 如果没有选项，对于多选题和单选题至少返回空Map
            if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE || 
                question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                System.err.println("AdminController - 警告 - 题目ID: " + question.getId() + ", 题型: " + question.getType() + " 没有选项数据");
                vo.setOptions(new java.util.HashMap<>());
            }
        }
        
        return vo;
    }
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("未找到认证令牌");
    }
}
