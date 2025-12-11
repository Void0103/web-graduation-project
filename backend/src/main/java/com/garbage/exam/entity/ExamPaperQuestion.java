package com.garbage.exam.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "exam_paper_question")
@Data
public class ExamPaperQuestion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "paper_id", nullable = false)
    private Long paperId;
    
    @Column(name = "question_id", nullable = false)
    private Long questionId;
    
    @Column(nullable = false)
    private Integer score = 5;
    
    @Column(nullable = false)
    private Integer sort = 0;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", insertable = false, updatable = false)
    private Question question;
}

