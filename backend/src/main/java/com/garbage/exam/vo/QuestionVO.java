package com.garbage.exam.vo;

import com.garbage.exam.entity.Question;
import lombok.Data;

import java.util.Map;

@Data
public class QuestionVO {
    private Long id;
    private String content;
    private Question.QuestionType type;
    private Map<String, String> options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private String imageUrl;
    private Integer score; // 题目分数（在试卷中）
    private Integer sort;
    private Integer status;
}

