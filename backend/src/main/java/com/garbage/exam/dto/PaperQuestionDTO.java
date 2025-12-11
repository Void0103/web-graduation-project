package com.garbage.exam.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaperQuestionDTO {
    @NotNull(message = "题目ID不能为空")
    private Long questionId;
    
    @NotNull(message = "题目分数不能为空")
    private Integer score;
    
    private Integer sort;
}

