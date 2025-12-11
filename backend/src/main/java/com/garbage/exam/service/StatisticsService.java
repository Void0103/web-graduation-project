package com.garbage.exam.service;

import com.garbage.exam.entity.ExamRecord;
import com.garbage.exam.entity.ExamPaper;
import com.garbage.exam.entity.User;
import com.garbage.exam.repository.ExamRecordRepository;
import com.garbage.exam.repository.ExamAnswerRepository;
import com.garbage.exam.repository.QuestionRepository;
import com.garbage.exam.repository.ExamPaperRepository;
import com.garbage.exam.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final ExamRecordRepository examRecordRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final QuestionRepository questionRepository;
    private final ExamPaperRepository examPaperRepository;
    private final UserRepository userRepository;
    
    /**
     * 获取总体统计信息
     */
    public Map<String, Object> getOverallStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总考试次数
        long totalExams = examRecordRepository.count();
        stats.put("totalExams", totalExams);
        
        // 已完成考试次数
        long completedExams = examRecordRepository.findAll().stream()
            .filter(r -> r.getStatus() != null && r.getStatus() == 1)
            .count();
        stats.put("completedExams", completedExams);
        
        // 进行中考试次数
        long inProgressExams = totalExams - completedExams;
        stats.put("inProgressExams", inProgressExams);
        
        // 总题目数
        long totalQuestions = questionRepository.count();
        stats.put("totalQuestions", totalQuestions);
        
        // 平均分
        List<ExamRecord> completedRecords = examRecordRepository.findAll().stream()
            .filter(r -> r.getStatus() == 1 && r.getTotalScore() != null)
            .toList();
        
        if (!completedRecords.isEmpty()) {
            double avgScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
            .average()
            .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);
        } else {
            stats.put("averageScore", 0);
        }
        
        // 及格率
        if (!completedRecords.isEmpty()) {
            long passedCount = completedRecords.stream()
                .filter(r -> r.getTotalScore() != null && r.getTotalScore() >= 60)
                .count();
            double passRate = (double) passedCount / completedRecords.size() * 100;
            stats.put("passRate", Math.round(passRate * 100.0) / 100.0);
        } else {
            stats.put("passRate", 0);
        }
        
        return stats;
    }
    
    /**
     * 获取试卷统计信息
     */
    public Map<String, Object> getPaperStatistics(Long paperId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<ExamRecord> records = examRecordRepository.findByPaperIdOrderByCreatedTimeDesc(paperId);
        List<ExamRecord> completedRecords = records.stream()
            .filter(r -> r.getStatus() != null && r.getStatus() == 1 && r.getTotalScore() != null)
            .collect(Collectors.toList());
        
        stats.put("totalExams", records.size());
        stats.put("completedExams", completedRecords.size());
        
        if (!completedRecords.isEmpty()) {
            // 平均分
            double avgScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
                .average()
                .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);
            
            // 最高分
            int maxScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
                .max()
                .orElse(0);
            stats.put("maxScore", maxScore);
            
            // 最低分
            int minScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
                .min()
                .orElse(0);
            stats.put("minScore", minScore);
            
            // 及格率
            long passedCount = completedRecords.stream()
                .filter(r -> r.getTotalScore() != null && r.getTotalScore() >= 60)
                .count();
            double passRate = (double) passedCount / completedRecords.size() * 100;
            stats.put("passRate", Math.round(passRate * 100.0) / 100.0);
        } else {
            stats.put("averageScore", 0);
            stats.put("maxScore", 0);
            stats.put("minScore", 0);
            stats.put("passRate", 0);
        }
        
        return stats;
    }
    
    /**
     * 获取用户统计信息
     */
    public Map<String, Object> getUserStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<ExamRecord> records = examRecordRepository.findByUserIdOrderByCreatedTimeDesc(userId);
        List<ExamRecord> completedRecords = records.stream()
            .filter(r -> r.getStatus() != null && r.getStatus() == 1 && r.getTotalScore() != null)
            .collect(Collectors.toList());
        
        stats.put("totalExams", records.size());
        stats.put("completedExams", completedRecords.size());
        
        if (!completedRecords.isEmpty()) {
            // 平均分
            double avgScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
                .average()
                .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);
            
            // 最高分
            int maxScore = completedRecords.stream()
                .mapToInt(ExamRecord::getTotalScore)
                .max()
                .orElse(0);
            stats.put("maxScore", maxScore);
            
            // 及格次数
            long passedCount = completedRecords.stream()
                .filter(r -> r.getTotalScore() != null && r.getTotalScore() >= 60)
                .count();
            stats.put("passedCount", passedCount);
        } else {
            stats.put("averageScore", 0);
            stats.put("maxScore", 0);
            stats.put("passedCount", 0);
        }
        
        return stats;
    }
    
    /**
     * 获取按日期统计的考试数据（最近30天）
     */
    public Map<String, Object> getDailyStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29);
        
        List<ExamRecord> allRecords = examRecordRepository.findAll();
        
        // 按日期分组统计
        Map<String, Long> dailyCounts = new LinkedHashMap<>();
        Map<String, Long> dailyCompletedCounts = new LinkedHashMap<>();
        
        // 初始化30天的数据
        for (int i = 29; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dailyCounts.put(dateStr, 0L);
            dailyCompletedCounts.put(dateStr, 0L);
        }
        
        // 统计实际数据
        for (ExamRecord record : allRecords) {
            if (record.getCreatedTime() != null) {
                LocalDate recordDate = record.getCreatedTime().toLocalDate();
                if (!recordDate.isBefore(startDate) && !recordDate.isAfter(endDate)) {
                    String dateStr = recordDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    dailyCounts.put(dateStr, dailyCounts.getOrDefault(dateStr, 0L) + 1);
                    
                    if (record.getStatus() != null && record.getStatus() == 1) {
                        dailyCompletedCounts.put(dateStr, dailyCompletedCounts.getOrDefault(dateStr, 0L) + 1);
                    }
                }
            }
        }
        
        result.put("dates", new ArrayList<>(dailyCounts.keySet()));
        result.put("totalCounts", new ArrayList<>(dailyCounts.values()));
        result.put("completedCounts", new ArrayList<>(dailyCompletedCounts.values()));
        
        return result;
    }
    
    /**
     * 获取分数分布统计
     */
    public Map<String, Object> getScoreDistribution() {
        Map<String, Object> result = new HashMap<>();
        
        List<ExamRecord> completedRecords = examRecordRepository.findAll().stream()
            .filter(r -> r.getStatus() != null && r.getStatus() == 1 && r.getTotalScore() != null)
            .collect(Collectors.toList());
        
        // 分数区间：0-59, 60-69, 70-79, 80-89, 90-100
        long[] distribution = new long[5];
        String[] labels = {"0-59分", "60-69分", "70-79分", "80-89分", "90-100分"};
        
        for (ExamRecord record : completedRecords) {
            int score = record.getTotalScore();
            if (score < 60) {
                distribution[0]++;
            } else if (score < 70) {
                distribution[1]++;
            } else if (score < 80) {
                distribution[2]++;
            } else if (score < 90) {
                distribution[3]++;
            } else {
                distribution[4]++;
            }
        }
        
        result.put("labels", Arrays.asList(labels));
        result.put("values", Arrays.stream(distribution).boxed().collect(Collectors.toList()));
        
        return result;
    }
    
    /**
     * 获取试卷统计列表
     */
    public List<Map<String, Object>> getPaperStatisticsList() {
        List<ExamPaper> papers = examPaperRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (ExamPaper paper : papers) {
            Map<String, Object> paperStats = new HashMap<>();
            paperStats.put("paperId", paper.getId());
            paperStats.put("paperTitle", paper.getTitle());
            
            List<ExamRecord> records = examRecordRepository.findByPaperIdOrderByCreatedTimeDesc(paper.getId());
            List<ExamRecord> completedRecords = records.stream()
                .filter(r -> r.getStatus() != null && r.getStatus() == 1 && r.getTotalScore() != null)
                .collect(Collectors.toList());
            
            paperStats.put("totalExams", records.size());
            paperStats.put("completedExams", completedRecords.size());
            
            if (!completedRecords.isEmpty()) {
                double avgScore = completedRecords.stream()
                    .mapToInt(ExamRecord::getTotalScore)
                    .average()
                    .orElse(0.0);
                paperStats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);
                
                int maxScore = completedRecords.stream()
                    .mapToInt(ExamRecord::getTotalScore)
                    .max()
                    .orElse(0);
                paperStats.put("maxScore", maxScore);
                
                long passedCount = completedRecords.stream()
                    .filter(r -> r.getTotalScore() != null && r.getTotalScore() >= 60)
                    .count();
                double passRate = (double) passedCount / completedRecords.size() * 100;
                paperStats.put("passRate", Math.round(passRate * 100.0) / 100.0);
            } else {
                paperStats.put("averageScore", 0);
                paperStats.put("maxScore", 0);
                paperStats.put("passRate", 0);
            }
            
            result.add(paperStats);
        }
        
        return result;
    }
    
    /**
     * 获取用户统计列表
     */
    public List<Map<String, Object>> getUserStatisticsList() {
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (User user : users) {
            Map<String, Object> userStats = new HashMap<>();
            userStats.put("userId", user.getId());
            userStats.put("username", user.getUsername());
            
            List<ExamRecord> records = examRecordRepository.findByUserIdOrderByCreatedTimeDesc(user.getId());
            List<ExamRecord> completedRecords = records.stream()
                .filter(r -> r.getStatus() != null && r.getStatus() == 1 && r.getTotalScore() != null)
                .collect(Collectors.toList());
            
            userStats.put("totalExams", records.size());
            userStats.put("completedExams", completedRecords.size());
            
            if (!completedRecords.isEmpty()) {
                double avgScore = completedRecords.stream()
                    .mapToInt(ExamRecord::getTotalScore)
                    .average()
                    .orElse(0.0);
                userStats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);
                
                int maxScore = completedRecords.stream()
                    .mapToInt(ExamRecord::getTotalScore)
                    .max()
                    .orElse(0);
                userStats.put("maxScore", maxScore);
                
                long passedCount = completedRecords.stream()
                    .filter(r -> r.getTotalScore() != null && r.getTotalScore() >= 60)
                    .count();
                userStats.put("passedCount", passedCount);
            } else {
                userStats.put("averageScore", 0);
                userStats.put("maxScore", 0);
                userStats.put("passedCount", 0);
            }
            
            result.add(userStats);
        }
        
        return result;
    }
}

