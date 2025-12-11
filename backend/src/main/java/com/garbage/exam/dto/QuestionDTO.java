package com.garbage.exam.dto;

import com.garbage.exam.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class QuestionDTO {
    private Long id;
    
    @NotBlank(message = "题目内容不能为空")
    private String content;
    
    @NotNull(message = "题型不能为空")
    private Question.QuestionType type;
    
    private Map<String, String> options; // 选项（单选题使用）
    
    @NotBlank(message = "正确答案不能为空")
    private String answer;
    
    private String analysis;
    
    @NotNull(message = "难度不能为空")
    private Integer difficulty = 1; // 1-5
    
    private String imageUrl;
    
    private Integer sort = 0;
    
    private Integer status = 1;
}

