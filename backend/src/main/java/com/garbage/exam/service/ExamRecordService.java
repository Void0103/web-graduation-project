package com.garbage.exam.service;

import com.garbage.exam.entity.ExamRecord;
import com.garbage.exam.entity.User;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.ExamRecordRepository;
import com.garbage.exam.vo.ExamRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamRecordService {
    
    private final ExamRecordRepository examRecordRepository;
    
    /**
     * 获取用户的所有考试记录
     */
    public List<ExamRecordVO> getUserRecords(Long userId) {
        List<ExamRecord> records = examRecordRepository.findByUserIdOrderByCreatedTimeDesc(userId);
        return records.stream()
            .map(ExamRecordVO::from)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取用户的已完成考试记录
     */
    public List<ExamRecordVO> getUserCompletedRecords(Long userId) {
        List<ExamRecord> records = examRecordRepository.findByUserIdOrderByCreatedTimeDesc(userId);
        return records.stream()
            .filter(r -> r.getStatus() != null && r.getStatus() == 1)
            .map(ExamRecordVO::from)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取考试记录详情
     */
    public ExamRecordVO getRecordDetail(Long recordId, Long userId) {
        ExamRecord record = examRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("考试记录不存在"));
        
        if (!record.getUserId().equals(userId)) {
            throw new RuntimeException("无权查看此考试记录");
        }
        
        return ExamRecordVO.from(record);
    }
    
    /**
     * 删除考试记录
     * 普通用户只能删除自己的记录，管理员可以删除所有记录
     */
    @Transactional
    public void deleteRecord(Long recordId, Long userId, String userRole) {
        ExamRecord record = examRecordRepository.findById(recordId)
            .orElseThrow(() -> new BusinessException("考试记录不存在"));
        
        // 检查权限：管理员可以删除所有记录，普通用户只能删除自己的记录
        if (!User.Role.ADMIN.name().equals(userRole) && !record.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此考试记录");
        }
        
        // 删除考试记录（级联删除会自动删除相关的答案记录）
        examRecordRepository.delete(record);
    }
}

