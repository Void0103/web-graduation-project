package com.garbage.exam.config;

import com.garbage.exam.entity.*;
import com.garbage.exam.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 数据初始化器
 * 应用启动时自动创建或更新测试用户
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ExamPaperRepository examPaperRepository;
    private final ExamPaperQuestionRepository examPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    
    @Override
    public void run(String... args) {
        // 初始化管理员用户
        initAdminUser();
        // 初始化测试用户
        initTestUser();
        // 初始化试卷数据
        initExamPaper();
    }
    
    private void initAdminUser() {
        userRepository.findByUsername("admin").ifPresentOrElse(
            user -> {
                // 如果用户存在，检查并更新密码（确保密码正确）
                String currentPassword = user.getPassword();
                if (currentPassword == null || currentPassword.isEmpty() || 
                    !passwordEncoder.matches("123456", currentPassword)) {
                    user.setPassword(passwordEncoder.encode("123456"));
                    userRepository.save(user);
                    System.out.println("✓ 管理员密码已更新");
                } else {
                    System.out.println("✓ 管理员密码正确，无需更新");
                }
            },
            () -> {
                // 如果用户不存在，创建新用户
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456"));
                admin.setRealName("系统管理员");
                admin.setEmail("admin@example.com");
                admin.setPhone("13800138000");
                admin.setRole(User.Role.ADMIN);
                admin.setStatus(1);
                // createdTime 和 updatedTime 由 @CreatedDate 和 @LastModifiedDate 自动管理
                userRepository.save(admin);
                System.out.println("✓ 管理员用户已创建");
            }
        );
    }
    
    private void initTestUser() {
        userRepository.findByUsername("user1").ifPresentOrElse(
            user -> {
                // 如果用户存在，检查并更新密码（确保密码正确）
                String currentPassword = user.getPassword();
                if (currentPassword == null || currentPassword.isEmpty() || 
                    !passwordEncoder.matches("123456", currentPassword)) {
                    user.setPassword(passwordEncoder.encode("123456"));
                    userRepository.save(user);
                    System.out.println("✓ 测试用户密码已更新");
                } else {
                    System.out.println("✓ 测试用户密码正确，无需更新");
                }
            },
            () -> {
                // 如果用户不存在，创建新用户
                User testUser = new User();
                testUser.setUsername("user1");
                testUser.setPassword(passwordEncoder.encode("123456"));
                testUser.setRealName("张三");
                testUser.setEmail("zhangsan@example.com");
                testUser.setPhone("13900139000");
                testUser.setRole(User.Role.USER);
                testUser.setStatus(1);
                // createdTime 和 updatedTime 由 @CreatedDate 和 @LastModifiedDate 自动管理
                userRepository.save(testUser);
                System.out.println("✓ 测试用户已创建");
            }
        );
    }
    
    private void initExamPaper() {
        // 检查是否有题目数据
        List<Question> questions = questionRepository.findAll();
        if (questions.isEmpty()) {
            System.out.println("⚠ 没有题目数据，跳过试卷初始化");
            return;
        }
        
        // 检查试卷是否存在
        examPaperRepository.findById(1L).ifPresentOrElse(
            paper -> {
                // 如果试卷存在但未发布，更新为已发布
                if (paper.getStatus() != 1) {
                    paper.setStatus(1);
                    examPaperRepository.save(paper);
                    System.out.println("✓ 试卷已更新为已发布状态");
                } else {
                    System.out.println("✓ 试卷已存在且已发布");
                }
            },
            () -> {
                // 如果试卷不存在，创建新试卷
                ExamPaper paper = new ExamPaper();
                paper.setTitle("垃圾分类知识考试");
                paper.setDescription("测试您对垃圾分类知识的掌握程度");
                paper.setTotalScore(100);
                paper.setPassScore(60);
                paper.setDuration(30); // 30分钟
                paper.setQuestionCount(Math.min(questions.size(), 10)); // 最多10题
                paper.setStatus(1); // 已发布
                
                // 获取管理员ID
                User admin = userRepository.findByUsername("admin").orElse(null);
                if (admin != null) {
                    paper.setCreatorId(admin.getId());
                }
                
                paper = examPaperRepository.save(paper);
                System.out.println("✓ 试卷已创建，ID: " + paper.getId());
                
                // 创建试卷题目关联（选择前10题）
                List<Question> selectedQuestions = questions.stream()
                    .limit(10)
                    .collect(Collectors.toList());
                
                int sort = 0;
                for (Question question : selectedQuestions) {
                    ExamPaperQuestion paperQuestion = new ExamPaperQuestion();
                    paperQuestion.setPaperId(paper.getId());
                    paperQuestion.setQuestionId(question.getId());
                    paperQuestion.setScore(100 / selectedQuestions.size()); // 平均分配分数
                    paperQuestion.setSort(sort++);
                    examPaperQuestionRepository.save(paperQuestion);
                }
                
                System.out.println("✓ 试卷题目已关联，共 " + selectedQuestions.size() + " 题");
            }
        );
    }
}

