package com.garbage.exam.service;

import com.garbage.exam.dto.ExamPaperDTO;
import com.garbage.exam.dto.PaperQuestionDTO;
import com.garbage.exam.entity.ExamPaper;
import com.garbage.exam.entity.ExamPaperQuestion;
import com.garbage.exam.entity.ExamRecord;
import com.garbage.exam.entity.Question;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.ExamPaperQuestionRepository;
import com.garbage.exam.repository.ExamPaperRepository;
import com.garbage.exam.repository.ExamRecordRepository;
import com.garbage.exam.repository.QuestionRepository;
import com.garbage.exam.vo.ExamPaperDetailVO;
import com.garbage.exam.vo.PaperQuestionDetailVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamPaperService {
    
    private final ExamPaperRepository examPaperRepository;
    private final ExamPaperQuestionRepository examPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamRecordRepository examRecordRepository;
    private final ObjectMapper objectMapper;
    
    @Transactional
    public ExamPaper createPaper(ExamPaperDTO dto, Long creatorId) {
        ExamPaper paper = new ExamPaper();
        paper.setTitle(dto.getTitle());
        paper.setDescription(dto.getDescription());
        paper.setTotalScore(dto.getTotalScore());
        paper.setPassScore(dto.getPassScore());
        paper.setDuration(dto.getDuration());
        paper.setQuestionCount(dto.getQuestionCount());
        paper.setCreatorId(creatorId);
        paper.setStatus(dto.getStatus());
        
        paper = examPaperRepository.save(paper);
        
        // 保存试卷题目关联
        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            List<PaperQuestionDTO> distinctQuestions = deduplicateQuestions(dto.getQuestions());
            savePaperQuestionsWithValidation(paper.getId(), distinctQuestions);
            // 如果未显式传入题目数量，按去重后的数量更新
            if (dto.getQuestionCount() == null) {
                paper.setQuestionCount(distinctQuestions.size());
            }
        }
        
        return paper;
    }
    
    @Transactional
    public ExamPaper updatePaper(Long id, ExamPaperDTO dto, Long creatorId) {
        ExamPaper paper = examPaperRepository.findById(id)
            .orElseThrow(() -> new BusinessException("试卷不存在"));
        
        // 管理员之间可以互相修改对方创建的试卷（权限由 Spring Security 控制，只有管理员可以访问此接口）
        
        paper.setTitle(dto.getTitle());
        paper.setDescription(dto.getDescription());
        paper.setTotalScore(dto.getTotalScore());
        paper.setPassScore(dto.getPassScore());
        paper.setDuration(dto.getDuration());
        // 如果前端没有传questionCount，使用现有值或根据questions计算
        if (dto.getQuestionCount() != null) {
            paper.setQuestionCount(dto.getQuestionCount());
        } else if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            paper.setQuestionCount(dto.getQuestions().size());
        }
        paper.setStatus(dto.getStatus());
        
        // 删除旧的题目关联（如果提供了新的题目列表）
        if (dto.getQuestions() != null) {
            // 使用批量删除，确保在插入前清理旧数据，避免唯一约束冲突
            examPaperQuestionRepository.deleteByPaperId(id);
            
            // 保存新的题目关联
            if (!dto.getQuestions().isEmpty()) {
                List<PaperQuestionDTO> distinctQuestions = deduplicateQuestions(dto.getQuestions());
                savePaperQuestionsWithValidation(paper.getId(), distinctQuestions);
                
                // 更新题目数量
                if (dto.getQuestionCount() == null) {
                    paper.setQuestionCount(distinctQuestions.size());
                }
            }
        }
        
        return examPaperRepository.save(paper);
    }
    
    @Transactional
    public void deletePaper(Long id, Long creatorId) {
        ExamPaper paper = examPaperRepository.findById(id)
            .orElseThrow(() -> new BusinessException("试卷不存在"));
        
        // 管理员之间可以互相删除对方创建的试卷（权限由 Spring Security 控制，只有管理员可以访问此接口）
        
        // 删除该试卷的所有考试记录（会级联删除答案记录）
        List<ExamRecord> records = examRecordRepository.findByPaperIdOrderByCreatedTimeDesc(id);
        if (!records.isEmpty()) {
            examRecordRepository.deleteAll(records);
        }
        
        // 删除题目关联
        examPaperQuestionRepository.findByPaperIdOrderBySortAsc(id).forEach(
            examPaperQuestionRepository::delete
        );
        
        // 删除试卷
        examPaperRepository.delete(paper);
    }
    
    public List<ExamPaper> getAllPapers() {
        return examPaperRepository.findAll();
    }
    
    public List<ExamPaper> getPublishedPapers() {
        return examPaperRepository.findByStatusOrderByCreatedTimeDesc(1);
    }
    
    public ExamPaper getPaperById(Long id) {
        return examPaperRepository.findById(id)
            .orElseThrow(() -> new BusinessException("试卷不存在"));
    }
    
    public ExamPaperDetailVO getPaperDetailById(Long id) {
        ExamPaper paper = examPaperRepository.findById(id)
            .orElseThrow(() -> new BusinessException("试卷不存在"));
        
        ExamPaperDetailVO vo = new ExamPaperDetailVO();
        vo.setId(paper.getId());
        vo.setTitle(paper.getTitle());
        vo.setDescription(paper.getDescription());
        vo.setTotalScore(paper.getTotalScore());
        vo.setPassScore(paper.getPassScore());
        vo.setDuration(paper.getDuration());
        vo.setQuestionCount(paper.getQuestionCount());
        vo.setStatus(paper.getStatus());
        
        // 加载题目关联
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository
            .findByPaperIdOrderBySortAsc(id);
        
        List<PaperQuestionDetailVO> questionVOs = paperQuestions.stream().map(pq -> {
            PaperQuestionDetailVO qvo = new PaperQuestionDetailVO();
            qvo.setQuestionId(pq.getQuestionId());
            qvo.setScore(pq.getScore());
            qvo.setSort(pq.getSort());
            return qvo;
        }).collect(Collectors.toList());
        
        vo.setQuestions(questionVOs);
        return vo;
    }
    
    /**
     * 按 questionId 去重题目，保留最后出现的一条，保持原有顺序。
     */
    private List<PaperQuestionDTO> deduplicateQuestions(List<PaperQuestionDTO> questions) {
        Map<Long, PaperQuestionDTO> distinctMap = new LinkedHashMap<>();
        for (PaperQuestionDTO pqDto : questions) {
            if (pqDto.getQuestionId() == null) {
                continue;
            }
            distinctMap.put(pqDto.getQuestionId(), pqDto);
        }
        return new ArrayList<>(distinctMap.values());
    }
    
    /**
     * 保存试卷题目关联，包含存在性校验与去重后的有序保存。
     */
    private void savePaperQuestionsWithValidation(Long paperId, List<PaperQuestionDTO> questions) {
        int sort = 0;
        for (PaperQuestionDTO pqDto : questions) {
            Question question = questionRepository.findById(pqDto.getQuestionId())
                .orElseThrow(() -> new BusinessException("题目不存在: " + pqDto.getQuestionId()));
            
            ExamPaperQuestion paperQuestion = new ExamPaperQuestion();
            paperQuestion.setPaperId(paperId);
            paperQuestion.setQuestionId(pqDto.getQuestionId());
            paperQuestion.setScore(pqDto.getScore() != null ? pqDto.getScore() : 10);
            paperQuestion.setSort(pqDto.getSort() != null ? pqDto.getSort() : sort++);
            examPaperQuestionRepository.save(paperQuestion);
        }
    }
}

