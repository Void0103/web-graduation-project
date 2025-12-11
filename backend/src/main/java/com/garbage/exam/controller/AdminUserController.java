package com.garbage.exam.controller;

import com.garbage.exam.dto.UserDTO;
import com.garbage.exam.service.UserService;
import com.garbage.exam.service.ExamRecordService;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.UserVO;
import com.garbage.exam.vo.ExamRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {
    
    private final UserService userService;
    private final ExamRecordService examRecordService;
    private final JwtTokenProvider tokenProvider;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserVO> users = userService.getAllUsers(pageable);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", users.getContent());
            result.put("total", users.getTotalElements());
            result.put("page", users.getNumber());
            result.put("size", users.getSize());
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
    
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getAllUsersList() {
        try {
            List<UserVO> users = userService.getAllUsers();
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", users);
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
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        try {
            UserVO user = userService.getUserById(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", user);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
            result.put("data", null);
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(
            @Valid @RequestBody UserDTO dto,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            tokenProvider.getUserIdFromToken(token); // 验证token
            
            UserVO user = userService.createUser(dto);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "用户创建成功");
            result.put("data", user);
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
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDTO dto,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            tokenProvider.getUserIdFromToken(token); // 验证token
            
            UserVO user = userService.updateUser(id, dto);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "用户更新成功");
            result.put("data", user);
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
    public ResponseEntity<Map<String, Object>> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            String token = extractToken(request);
            tokenProvider.getUserIdFromToken(token); // 验证token
            
            userService.deleteUser(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "用户删除成功");
            result.put("data", null);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
            result.put("data", null);
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
    }
    
    @GetMapping("/{id}/records")
    public ResponseEntity<Map<String, Object>> getUserRecords(@PathVariable Long id) {
        try {
            List<ExamRecordVO> records = examRecordService.getUserRecords(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "获取成功");
            result.put("data", records);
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
    
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new RuntimeException("未找到认证令牌");
    }
}

