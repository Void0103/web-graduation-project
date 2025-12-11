package com.garbage.exam.vo;

import com.garbage.exam.entity.ExamRecord;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExamRecordVO {
    private Long id;
    private Long userId;
    private Long paperId;
    private String paperTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime submitTime;
    private Integer totalScore;
    private Integer status; // 0进行中,1已完成
    private Integer passScore;
    private Boolean passed; // 是否及格
    
    public static ExamRecordVO from(ExamRecord record) {
        ExamRecordVO vo = new ExamRecordVO();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setPaperId(record.getPaperId());
        
        // 处理试卷信息
        if (record.getExamPaper() != null) {
            vo.setPaperTitle(record.getExamPaper().getTitle());
            vo.setPassScore(record.getExamPaper().getPassScore());
        } else {
            // 如果试卷信息未加载，设置默认值
            vo.setPaperTitle("未知试卷");
        }
        
        vo.setStartTime(record.getStartTime());
        vo.setEndTime(record.getEndTime());
        vo.setSubmitTime(record.getSubmitTime());
        vo.setTotalScore(record.getTotalScore());
        vo.setStatus(record.getStatus() != null ? record.getStatus() : 0);
        
        // 判断是否及格
        if (record.getTotalScore() != null && vo.getPassScore() != null) {
            vo.setPassed(record.getTotalScore() >= vo.getPassScore());
        } else {
            vo.setPassed(false);
        }
        
        return vo;
    }
}

