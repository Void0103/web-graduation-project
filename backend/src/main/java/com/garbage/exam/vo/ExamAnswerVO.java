package com.garbage.exam.vo;

import lombok.Data;

@Data
public class ExamAnswerVO {
    private Long questionId;
    private String content;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private Integer score;
    private String analysis;
}

