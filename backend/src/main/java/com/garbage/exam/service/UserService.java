package com.garbage.exam.service;

import com.garbage.exam.dto.UserDTO;
import com.garbage.exam.entity.User;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.UserRepository;
import com.garbage.exam.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public Page<UserVO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserVO::from);
    }
    
    public List<UserVO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserVO::from)
                .collect(Collectors.toList());
    }
    
    public UserVO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return UserVO.from(user);
    }
    
    @Transactional
    public UserVO createUser(UserDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        if (dto.getEmail() != null && userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole() != null ? dto.getRole() : User.Role.USER);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        
        user = userRepository.save(user);
        return UserVO.from(user);
    }
    
    @Transactional
    public UserVO updateUser(Long id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查用户名是否被其他用户使用
        if (dto.getUsername() != null && !dto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(dto.getUsername())) {
                throw new BusinessException("用户名已存在");
            }
            user.setUsername(dto.getUsername());
        }
        
        // 检查邮箱是否被其他用户使用
        if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessException("邮箱已被注册");
            }
            user.setEmail(dto.getEmail());
        }
        
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        if (dto.getRealName() != null) {
            user.setRealName(dto.getRealName());
        }
        
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }
        
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        
        user = userRepository.save(user);
        return UserVO.from(user);
    }
    
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 不能删除自己
        // 这里可以根据需要添加更多检查
        
        userRepository.delete(user);
    }
}

