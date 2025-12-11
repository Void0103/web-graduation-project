package com.garbage.exam.service;

import com.garbage.exam.dto.QuestionDTO;
import com.garbage.exam.entity.Question;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuestionService {
    
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    
    @Transactional
    public Question createQuestion(QuestionDTO dto, Long creatorId) {
        Question question = new Question();
        question.setContent(dto.getContent());
        question.setType(dto.getType());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setImageUrl(dto.getImageUrl());
        question.setSort(dto.getSort());
        question.setStatus(dto.getStatus());
        question.setCreatorId(creatorId);
        
        // 转换选项为JSON
        if (dto.getOptions() != null && !dto.getOptions().isEmpty()) {
            try {
                String optionsJson = objectMapper.writeValueAsString(dto.getOptions());
                question.setOptions(optionsJson);
            } catch (Exception e) {
                throw new BusinessException("选项格式错误");
            }
        }
        
        return questionRepository.save(question);
    }
    
    @Transactional
    public Question updateQuestion(Long id, QuestionDTO dto, Long creatorId) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new BusinessException("题目不存在"));
        
        // 管理员之间可以互相修改对方创建的题目（权限由 Spring Security 控制，只有管理员可以访问此接口）
        
        question.setContent(dto.getContent());
        question.setType(dto.getType());
        question.setAnswer(dto.getAnswer());
        question.setAnalysis(dto.getAnalysis());
        question.setDifficulty(dto.getDifficulty());
        question.setImageUrl(dto.getImageUrl());
        question.setSort(dto.getSort());
        question.setStatus(dto.getStatus());
        
        // 转换选项为JSON
        if (dto.getOptions() != null && !dto.getOptions().isEmpty()) {
            try {
                String optionsJson = objectMapper.writeValueAsString(dto.getOptions());
                question.setOptions(optionsJson);
            } catch (Exception e) {
                throw new BusinessException("选项格式错误");
            }
        } else {
            question.setOptions(null);
        }
        
        return questionRepository.save(question);
    }
    
    @Transactional
    public void deleteQuestion(Long id, Long creatorId) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new BusinessException("题目不存在"));
        
        // 管理员之间可以互相删除对方创建的题目（权限由 Spring Security 控制，只有管理员可以访问此接口）
        
        questionRepository.delete(question);
    }
    
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }
    
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
            .orElseThrow(() -> new BusinessException("题目不存在"));
    }
}

