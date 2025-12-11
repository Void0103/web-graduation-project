package com.garbage.exam.service;

import com.garbage.exam.dto.LoginRequest;
import com.garbage.exam.dto.RegisterRequest;
import com.garbage.exam.entity.User;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.UserRepository;
import com.garbage.exam.utils.JwtTokenProvider;
import com.garbage.exam.vo.AuthResponse;
import com.garbage.exam.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (user.getStatus() == 0) {
            throw new BusinessException("用户已被禁用");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
        
        String token = tokenProvider.generateToken(user);
        return AuthResponse.builder()
            .token(token)
            .userInfo(UserVO.from(user))
            .build();
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(User.Role.USER);
        user.setStatus(1);
        
        user = userRepository.save(user);
        
        String token = tokenProvider.generateToken(user);
        return AuthResponse.builder()
            .token(token)
            .userInfo(UserVO.from(user))
            .build();
    }
}

