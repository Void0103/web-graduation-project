package com.garbage.exam.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_answer")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ExamAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "record_id", nullable = false)
    private Long recordId;
    
    @Column(name = "question_id", nullable = false)
    private Long questionId;
    
    @Column(name = "user_answer", length = 500)
    private String userAnswer;
    
    @Column(name = "is_correct")
    private Integer isCorrect; // 0错误,1正确
    
    @Column
    private Integer score;
    
    @CreatedDate
    @Column(name = "created_time", updatable = false)
    private LocalDateTime createdTime;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", insertable = false, updatable = false)
    private Question question;
}

