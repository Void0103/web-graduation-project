package com.garbage.exam.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具类
 * 用于生成BCrypt加密的密码哈希值
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成密码123456的哈希值
        String password = "123456";
        String hashedPassword = encoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("BCrypt哈希值: " + hashedPassword);
        System.out.println();
        
        // 验证密码
        boolean matches = encoder.matches(password, hashedPassword);
        System.out.println("密码验证结果: " + matches);
        
        // 生成多个不同的哈希值（每次加密结果都不同，但都能验证通过）
        System.out.println("\n生成多个哈希值（用于测试）:");
        for (int i = 0; i < 3; i++) {
            String hash = encoder.encode(password);
            System.out.println("哈希值 " + (i + 1) + ": " + hash);
            System.out.println("  验证: " + encoder.matches(password, hash));
        }
    }
}

