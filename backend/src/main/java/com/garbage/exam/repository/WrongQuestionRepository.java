package com.garbage.exam.repository;

import com.garbage.exam.entity.WrongQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WrongQuestionRepository extends JpaRepository<WrongQuestion, Long> {
    List<WrongQuestion> findByUserIdOrderByLastWrongTimeDesc(Long userId);
    Optional<WrongQuestion> findByUserIdAndQuestionId(Long userId, Long questionId);
    
    @Modifying
    @Query("UPDATE WrongQuestion wq SET wq.wrongCount = wq.wrongCount + 1, wq.lastWrongTime = CURRENT_TIMESTAMP WHERE wq.userId = :userId AND wq.questionId = :questionId")
    int incrementWrongCount(@Param("userId") Long userId, @Param("questionId") Long questionId);
}

