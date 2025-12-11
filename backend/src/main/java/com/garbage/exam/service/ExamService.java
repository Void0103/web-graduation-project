package com.garbage.exam.service;

import com.garbage.exam.dto.AnswerDTO;
import com.garbage.exam.entity.*;
import com.garbage.exam.exception.BusinessException;
import com.garbage.exam.repository.*;
import com.garbage.exam.vo.ExamAnswerVO;
import com.garbage.exam.vo.ExamPaperVO;
import com.garbage.exam.vo.ExamResultVO;
import com.garbage.exam.vo.QuestionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {
    
    private final ExamPaperRepository examPaperRepository;
    private final ExamRecordRepository examRecordRepository;
    private final ExamPaperQuestionRepository examPaperQuestionRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final QuestionRepository questionRepository;
    private final WrongQuestionRepository wrongQuestionRepository;
    private final ObjectMapper objectMapper;
    
    public ExamPaperVO startExam(Long paperId, Long userId) {
        // 检查试卷状态
        ExamPaper paper = examPaperRepository.findByIdAndStatus(paperId, 1)
            .orElseThrow(() -> new BusinessException("试卷不存在或未发布"));
        
        // 检查是否已有进行中的考试
        Optional<ExamRecord> existingRecord = examRecordRepository
            .findByUserIdAndPaperIdAndStatus(userId, paperId, 0);
        
        if (existingRecord.isPresent()) {
            return continueExam(existingRecord.get().getId());
        }
        
        // 创建考试记录
        ExamRecord record = new ExamRecord();
        record.setUserId(userId);
        record.setPaperId(paperId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus(0);
        record = examRecordRepository.save(record);
        
        // 获取试卷题目
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository
            .findByPaperIdWithQuestion(paperId);
        
        List<QuestionVO> questionVOs = paperQuestions.stream().map(pq -> {
            QuestionVO vo = convertToQuestionVO(pq.getQuestion());
            vo.setScore(pq.getScore());
            vo.setSort(pq.getSort()); // 设置排序字段
            return vo;
        }).collect(Collectors.toList());
        
        return ExamPaperVO.builder()
            .recordId(record.getId())
            .paperId(paper.getId())
            .title(paper.getTitle())
            .description(paper.getDescription())
            .totalScore(paper.getTotalScore())
            .passScore(paper.getPassScore())
            .duration(paper.getDuration())
            .startTime(record.getStartTime())
            .questions(questionVOs)
            .build();
    }

    public ExamResultVO getExamResult(Long recordId, Long userId) {
        ExamRecord record = examRecordRepository.findById(recordId)
            .orElseThrow(() -> new BusinessException("考试记录不存在"));

        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("无权查看该考试结果");
        }

        List<ExamAnswer> examAnswers = examAnswerRepository.findByRecordId(recordId);
        if (examAnswers.isEmpty()) {
            throw new BusinessException("未找到考试答案记录");
        }

        ExamPaper paper = examPaperRepository.findById(record.getPaperId())
            .orElse(null);

        int correctCount = (int) examAnswers.stream()
            .filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1)
            .count();
        int wrongCount = examAnswers.size() - correctCount;

        List<ExamAnswerVO> answerVOs = examAnswers.stream().map(answer -> {
            Question question = answer.getQuestion();
            if (question == null) {
                question = questionRepository.findById(answer.getQuestionId())
                    .orElse(null);
            }

            ExamAnswerVO vo = new ExamAnswerVO();
            vo.setQuestionId(answer.getQuestionId());
            vo.setUserAnswer(answer.getUserAnswer());
            vo.setIsCorrect(answer.getIsCorrect() != null && answer.getIsCorrect() == 1);
            vo.setScore(answer.getScore());

            if (question != null) {
                vo.setContent(question.getContent());
                vo.setCorrectAnswer(question.getAnswer());
                vo.setAnalysis(question.getAnalysis());
            }

            return vo;
        }).collect(Collectors.toList());

        int totalScore = record.getTotalScore() != null ? record.getTotalScore() : 0;
        int passScore = paper != null && paper.getPassScore() != null ? paper.getPassScore() : 60;

        return ExamResultVO.builder()
            .totalScore(totalScore)
            .correctCount(correctCount)
            .wrongCount(wrongCount)
            .answers(answerVOs)
            .passed(totalScore >= passScore)
            .build();
    }
    
    public ExamPaperVO continueExam(Long recordId) {
        ExamRecord record = examRecordRepository.findById(recordId)
            .orElseThrow(() -> new BusinessException("考试记录不存在"));
        
        if (record.getStatus() == 1) {
            throw new BusinessException("考试已完成，无法继续");
        }
        
        ExamPaper paper = examPaperRepository.findById(record.getPaperId())
            .orElseThrow(() -> new BusinessException("试卷不存在"));
        
        // 检查是否超时（基于服务器时间）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = record.getStartTime();
        long elapsedSeconds = java.time.Duration.between(startTime, now).getSeconds();
        long totalSeconds = paper.getDuration() * 60L;
        
        if (elapsedSeconds >= totalSeconds) {
            // 考试已超时，自动标记为已完成
            record.setStatus(1);
            record.setEndTime(now);
            record.setSubmitTime(now);
            // 如果还没有分数，设置为0
            if (record.getTotalScore() == null) {
                record.setTotalScore(0);
            }
            examRecordRepository.save(record);
            throw new BusinessException("考试时间已到，系统已自动交卷");
        }
        
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository
            .findByPaperIdWithQuestion(record.getPaperId());
        
        List<QuestionVO> questionVOs = paperQuestions.stream().map(pq -> {
            QuestionVO vo = convertToQuestionVO(pq.getQuestion());
            vo.setScore(pq.getScore());
            vo.setSort(pq.getSort()); // 设置排序字段
            return vo;
        }).collect(Collectors.toList());
        
        return ExamPaperVO.builder()
            .recordId(record.getId())
            .paperId(paper.getId())
            .title(paper.getTitle())
            .description(paper.getDescription())
            .totalScore(paper.getTotalScore())
            .passScore(paper.getPassScore())
            .duration(paper.getDuration())
            .startTime(record.getStartTime()) // 继续考试时也返回开始时间
            .questions(questionVOs)
            .build();
    }
    
    @Transactional
    public ExamResultVO submitExam(Long recordId, List<AnswerDTO> answers) {
        ExamRecord record = examRecordRepository.findById(recordId)
            .orElseThrow(() -> new BusinessException("考试记录不存在"));
        
        if (record.getStatus() == 1) {
            throw new BusinessException("考试已完成，无法重复提交");
        }
        
        // 获取试卷信息（后续需要使用）
        ExamPaper paper = examPaperRepository.findById(record.getPaperId())
            .orElseThrow(() -> new BusinessException("试卷不存在"));
        
        // 检查是否超时（即使超时也允许提交，但确保状态正确）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = record.getStartTime();
        long elapsedSeconds = java.time.Duration.between(startTime, now).getSeconds();
        long totalSeconds = paper.getDuration() * 60L;
        
        // 如果超时，记录日志但不阻止提交（前端应该已经处理了）
        if (elapsedSeconds >= totalSeconds) {
            System.out.println("警告：考试已超时，但仍允许提交答案");
        }
        
        // 获取试卷题目和分数
        List<ExamPaperQuestion> paperQuestions = examPaperQuestionRepository
            .findByPaperIdOrderBySortAsc(record.getPaperId());
        
        Map<Long, Integer> questionScoreMap = paperQuestions.stream()
            .collect(Collectors.toMap(ExamPaperQuestion::getQuestionId, ExamPaperQuestion::getScore));
        
        // 将用户提交的答案转换为Map，方便查找
        Map<Long, AnswerDTO> answerMap = answers.stream()
            .collect(Collectors.toMap(AnswerDTO::getQuestionId, answer -> answer));
        
        // 计算分数
        int totalScore = 0;
        int correctCount = 0;
        List<ExamAnswer> examAnswers = new ArrayList<>();
        List<ExamAnswerVO> answerVOs = new ArrayList<>();
        
        // 遍历试卷中的所有题目，确保每个题目都有答案记录（即使交白卷）
        for (ExamPaperQuestion paperQuestion : paperQuestions) {
            Long questionId = paperQuestion.getQuestionId();
            Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new BusinessException("题目不存在: " + questionId));
            
            // 获取用户答案（如果存在）
            AnswerDTO answerDTO = answerMap.get(questionId);
            String userAnswer = (answerDTO != null && answerDTO.getUserAnswer() != null) 
                ? answerDTO.getUserAnswer() : null;
            
            // 判断答案是否正确
            boolean isCorrect = false;
            String correctAnswer = question.getAnswer();
            
            if (userAnswer != null && !userAnswer.trim().isEmpty()) {
                // 用户有提交答案，进行判断
                if (question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                    // 单选题：答案完全匹配（忽略大小写）
                    isCorrect = correctAnswer != null && correctAnswer.equalsIgnoreCase(userAnswer);
                } else if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
                    // 多选题：答案集合匹配（顺序无关）
                    if (correctAnswer != null && userAnswer != null) {
                        String[] correctAnswers = correctAnswer.split(",");
                        String[] userAnswers = userAnswer.split(",");
                        if (correctAnswers.length == userAnswers.length) {
                            Arrays.sort(correctAnswers);
                            Arrays.sort(userAnswers);
                            isCorrect = Arrays.equals(correctAnswers, userAnswers);
                        }
                    }
                } else if (question.getType() == Question.QuestionType.JUDGMENT) {
                    // 判断题：答案匹配（支持"正确"/"错误"或"1"/"0"格式）
                    if (correctAnswer != null && userAnswer != null) {
                        String normalizedCorrect = normalizeJudgmentAnswer(correctAnswer);
                        String normalizedUser = normalizeJudgmentAnswer(userAnswer);
                        isCorrect = normalizedCorrect.equals(normalizedUser);
                    }
                }
            }
            // 如果用户没有提交答案，isCorrect 保持为 false
            
            int score = isCorrect ? questionScoreMap.getOrDefault(questionId, 5) : 0;
            
            if (isCorrect) {
                correctCount++;
            }
            
            ExamAnswer examAnswer = new ExamAnswer();
            examAnswer.setRecordId(recordId);
            examAnswer.setQuestionId(questionId);
            examAnswer.setUserAnswer(userAnswer); // 可能为null（交白卷）
            examAnswer.setIsCorrect(isCorrect ? 1 : 0);
            examAnswer.setScore(score);
            examAnswers.add(examAnswer);
            
            totalScore += score;
            
            // 记录错题（包括未答题）
            if (!isCorrect) {
                Optional<WrongQuestion> wrongQuestionOpt = wrongQuestionRepository
                    .findByUserIdAndQuestionId(record.getUserId(), questionId);
                
                if (wrongQuestionOpt.isPresent()) {
                    wrongQuestionRepository.incrementWrongCount(record.getUserId(), questionId);
                } else {
                    WrongQuestion wrongQuestion = new WrongQuestion();
                    wrongQuestion.setUserId(record.getUserId());
                    wrongQuestion.setQuestionId(questionId);
                    wrongQuestion.setWrongCount(1);
                    wrongQuestion.setLastWrongTime(LocalDateTime.now());
                    wrongQuestionRepository.save(wrongQuestion);
                }
            }
            
            // 构建答案VO
            ExamAnswerVO answerVO = new ExamAnswerVO();
            answerVO.setQuestionId(questionId);
            answerVO.setContent(question.getContent());
            answerVO.setUserAnswer(userAnswer); // 可能为null（交白卷）
            answerVO.setCorrectAnswer(question.getAnswer());
            answerVO.setIsCorrect(isCorrect);
            answerVO.setScore(score);
            answerVO.setAnalysis(question.getAnalysis());
            answerVOs.add(answerVO);
        }
        
        // 保存答案和更新记录
        examAnswerRepository.saveAll(examAnswers);
        record.setTotalScore(totalScore);
        record.setSubmitTime(LocalDateTime.now());
        record.setEndTime(LocalDateTime.now());
        record.setStatus(1);
        examRecordRepository.save(record);
        
        // 计算错误数量（总题数 - 正确数）
        int wrongCount = paperQuestions.size() - correctCount;
        
        return ExamResultVO.builder()
            .totalScore(totalScore)
            .correctCount(correctCount)
            .wrongCount(wrongCount)
            .answers(answerVOs)
            .passed(totalScore >= paper.getPassScore())
            .build();
    }
    
    /**
     * 标准化判断题答案（支持"正确"/"错误"和"1"/"0"格式）
     */
    private String normalizeJudgmentAnswer(String answer) {
        if (answer == null) return "";
        answer = answer.trim();
        if (answer.equals("1") || answer.equalsIgnoreCase("正确") || answer.equalsIgnoreCase("true")) {
            return "正确";
        } else if (answer.equals("0") || answer.equalsIgnoreCase("错误") || answer.equalsIgnoreCase("false")) {
            return "错误";
        }
        return answer;
    }
    
    private QuestionVO convertToQuestionVO(Question question) {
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
                // 清理JSON字符串（去除可能的空格和换行）
                String optionsJson = question.getOptions().trim();
                Map<String, String> options = objectMapper.readValue(
                    optionsJson,
                    new TypeReference<Map<String, String>>() {}
                );
                vo.setOptions(options);
                System.out.println("题目ID: " + question.getId() + ", 题型: " + question.getType() + ", 选项JSON: " + optionsJson);
                System.out.println("题目ID: " + question.getId() + ", 解析后选项: " + options);
            } catch (Exception e) {
                System.err.println("解析选项失败 - 题目ID: " + question.getId() + ", 题型: " + question.getType());
                System.err.println("选项JSON: " + question.getOptions());
                System.err.println("错误: " + e.getMessage());
                e.printStackTrace();
                // 对于多选题和单选题，确保至少返回空Map而不是null
                if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE || 
                    question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                    vo.setOptions(new HashMap<>());
                }
            }
        } else {
            // 如果没有选项，对于多选题和单选题至少返回空Map
            if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE || 
                question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                System.err.println("警告 - 题目ID: " + question.getId() + ", 题型: " + question.getType() + " 没有选项数据");
                vo.setOptions(new HashMap<>());
            }
        }
        
        return vo;
    }
}

