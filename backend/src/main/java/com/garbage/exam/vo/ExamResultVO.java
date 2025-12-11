package com.garbage.exam.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResultVO {
    private Integer totalScore;
    private Integer correctCount;
    private Integer wrongCount;
    private List<ExamAnswerVO> answers;
    private Boolean passed; // 是否及格
}

