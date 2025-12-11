package com.garbage.exam.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_paper")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ExamPaper {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "total_score", nullable = false)
    private Integer totalScore = 100;
    
    @Column(name = "pass_score", nullable = false)
    private Integer passScore = 60;
    
    @Column(nullable = false)
    private Integer duration; // 考试时长(分钟)
    
    @Column(name = "question_count", nullable = false)
    private Integer questionCount;
    
    @Column(nullable = false)
    private Integer status = 0; // 0草稿,1发布
    
    @Column(name = "creator_id")
    private Long creatorId;
    
    @CreatedDate
    @Column(name = "created_time", updatable = false)
    private LocalDateTime createdTime;
    
    @LastModifiedDate
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
}

