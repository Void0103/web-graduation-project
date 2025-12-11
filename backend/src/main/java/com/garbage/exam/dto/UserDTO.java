package com.garbage.exam.dto;

import com.garbage.exam.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password; // 可选，更新时如果不提供则不修改密码
    
    private String realName;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    private String phone;
    
    private User.Role role;
    
    private Integer status; // 0禁用,1启用
}

