package com.garbage.exam.repository;

import com.garbage.exam.entity.ExamPaperQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamPaperQuestionRepository extends JpaRepository<ExamPaperQuestion, Long> {
    List<ExamPaperQuestion> findByPaperIdOrderBySortAsc(Long paperId);
    
    @Query("SELECT epq FROM ExamPaperQuestion epq JOIN FETCH epq.question WHERE epq.paperId = :paperId ORDER BY epq.sort ASC")
    List<ExamPaperQuestion> findByPaperIdWithQuestion(@Param("paperId") Long paperId);
    
    @Modifying
    @Query("DELETE FROM ExamPaperQuestion epq WHERE epq.paperId = :paperId")
    void deleteByPaperId(@Param("paperId") Long paperId);
}

