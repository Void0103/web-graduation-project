package com.garbage.exam.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "question")
@Data
@EntityListeners(AuditingEntityListener.class)
public class Question {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type;
    
    @Column(columnDefinition = "JSON")
    private String options; // JSON格式存储选项
    
    @Column(nullable = false, length = 500)
    private String answer;
    
    @Column(columnDefinition = "TEXT")
    private String analysis;
    
    @Column(nullable = false)
    private Integer difficulty = 1; // 1-5
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Column(nullable = false)
    private Integer sort = 0;
    
    @Column(nullable = false)
    private Integer status = 1;
    
    @Column(name = "creator_id")
    private Long creatorId;
    
    @CreatedDate
    @Column(name = "created_time", updatable = false)
    private LocalDateTime createdTime;
    
    @LastModifiedDate
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
    
    public enum QuestionType {
        SINGLE_CHOICE,  // 单选题
        MULTIPLE_CHOICE, // 多选题
        JUDGMENT        // 判断题
    }
}

