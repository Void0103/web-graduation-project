package com.garbage.exam.service;

import com.garbage.exam.entity.Question;
import com.garbage.exam.entity.WrongQuestion;
import com.garbage.exam.repository.WrongQuestionRepository;
import com.garbage.exam.repository.QuestionRepository;
import com.garbage.exam.vo.QuestionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WrongQuestionService {
    
    private final WrongQuestionRepository wrongQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 获取用户的错题列表
     */
    public List<QuestionVO> getWrongQuestions(Long userId) {
        List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserIdOrderByLastWrongTimeDesc(userId);
        
        return wrongQuestions.stream().map(wq -> {
            Question question = questionRepository.findById(wq.getQuestionId())
                .orElse(null);
            if (question == null) {
                return null;
            }
            
            QuestionVO vo = new QuestionVO();
            vo.setId(question.getId());
            vo.setContent(question.getContent());
            vo.setType(question.getType());
            vo.setAnswer(question.getAnswer());
            vo.setAnalysis(question.getAnalysis());
            vo.setDifficulty(question.getDifficulty());
            vo.setImageUrl(question.getImageUrl());
            
            // 解析JSON选项
            if (question.getOptions() != null && !question.getOptions().isEmpty()) {
                try {
                    Map<String, String> options = objectMapper.readValue(
                        question.getOptions(),
                        new TypeReference<Map<String, String>>() {}
                    );
                    vo.setOptions(options);
                } catch (Exception e) {
                    // 忽略解析错误
                }
            }
            
            return vo;
        }).filter(q -> q != null).collect(Collectors.toList());
    }
    
    /**
     * 删除错题（从错题本中移除）
     */
    public void removeWrongQuestion(Long userId, Long questionId) {
        wrongQuestionRepository.findByUserIdAndQuestionId(userId, questionId)
            .ifPresent(wrongQuestionRepository::delete);
    }
    
    /**
     * 清空错题本
     */
    public void clearWrongQuestions(Long userId) {
        List<WrongQuestion> wrongQuestions = wrongQuestionRepository.findByUserIdOrderByLastWrongTimeDesc(userId);
        wrongQuestionRepository.deleteAll(wrongQuestions);
    }
}

