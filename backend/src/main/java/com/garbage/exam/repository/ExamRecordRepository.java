package com.garbage.exam.repository;

import com.garbage.exam.entity.ExamRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRecordRepository extends JpaRepository<ExamRecord, Long> {
    @Query("SELECT er FROM ExamRecord er LEFT JOIN FETCH er.examPaper WHERE er.userId = :userId ORDER BY er.createdTime DESC")
    List<ExamRecord> findByUserIdOrderByCreatedTimeDesc(@Param("userId") Long userId);
    
    List<ExamRecord> findByPaperIdOrderByCreatedTimeDesc(Long paperId);
    Optional<ExamRecord> findByUserIdAndPaperIdAndStatus(Long userId, Long paperId, Integer status);
}

