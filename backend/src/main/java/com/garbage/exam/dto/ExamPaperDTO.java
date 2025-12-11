package com.garbage.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
public class ExamPaperDTO {
    private Long id;
    
    @NotBlank(message = "试卷标题不能为空")
    private String title;
    
    private String description;
    
    @NotNull(message = "总分不能为空")
    @Min(value = 1, message = "总分必须大于0")
    private Integer totalScore = 100;
    
    @NotNull(message = "及格分数不能为空")
    @Min(value = 0, message = "及格分数不能小于0")
    private Integer passScore = 60;
    
    @NotNull(message = "考试时长不能为空")
    @Min(value = 1, message = "考试时长必须大于0")
    private Integer duration;
    
    private Integer questionCount;
    
    private Integer status = 0; // 0草稿,1发布
    
    private List<PaperQuestionDTO> questions; // 试卷题目列表
}

