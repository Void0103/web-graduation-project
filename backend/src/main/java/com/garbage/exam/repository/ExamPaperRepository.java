package com.garbage.exam.repository;

import com.garbage.exam.entity.ExamPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {
    List<ExamPaper> findByStatusOrderByCreatedTimeDesc(Integer status);
    Optional<ExamPaper> findByIdAndStatus(Long id, Integer status);
}

