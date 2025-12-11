package com.garbage.exam.vo;

import com.garbage.exam.entity.ExamPaper;
import lombok.Data;

import java.util.List;

@Data
public class ExamPaperDetailVO {
    private Long id;
    private String title;
    private String description;
    private Integer totalScore;
    private Integer passScore;
    private Integer duration;
    private Integer questionCount;
    private Integer status;
    private List<PaperQuestionDetailVO> questions;
}

