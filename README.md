# 垃圾分类考试系统

一个基于 Spring Boot 3.x + Vue 3 的垃圾分类知识考试系统。

## 技术栈

### 后端
- Spring Boot 3.2.0
- Java 21
- Spring Security + JWT
- Spring Data JPA
- MySQL 8.0

### 前端
- Vue 3
- Vue Router 4
- Pinia
- Element Plus
- Axios
- Vite

## 项目结构

```
.
├── backend/              # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/garbage/exam/
│   │       │   ├── config/        # 配置类
│   │       │   ├── controller/    # 控制器
│   │       │   ├── service/       # 服务层
│   │       │   ├── repository/    # 数据访问层
│   │       │   ├── entity/        # 实体类
│   │       │   ├── dto/           # 数据传输对象
│   │       │   ├── vo/            # 视图对象
│   │       │   ├── security/      # 安全配置
│   │       │   ├── exception/     # 异常处理
│   │       │   └── utils/         # 工具类
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
├── frontend/             # 前端项目
│   ├── src/
│   │   ├── api/         # API接口
│   │   ├── assets/      # 静态资源
│   │   ├── components/ # 组件
│   │   ├── router/      # 路由
│   │   ├── stores/      # Pinia状态管理
│   │   ├── views/       # 页面组件
│   │   ├── utils/       # 工具函数
│   │   └── styles/      # 样式文件
│   ├── package.json
│   └── vite.config.js
└── database/            # 数据库脚本
    └── init_all.sql     # 完整初始化脚本（包含表结构和测试数据）
```

## 功能特性

### 用户管理
- ✅ 用户注册/登录（现代化UI设计，带动画效果）
- ✅ JWT 认证
- ✅ 角色权限区分（考生/管理员）
- ✅ 个人信息管理
- ✅ 管理员用户管理（CRUD操作，查看用户考试记录）
- ✅ 用户状态管理（启用/禁用）

### 题库管理
- ✅ 题型管理（单选题/多选题/判断题）
- ✅ 题目增删改查
- ✅ 题目状态管理（启用/禁用）
- ✅ 题目难度设置（1-5级）
- ✅ 题目排序功能
- ✅ 题目图片支持
- ✅ ID 自动排序（默认按 ID 升序，支持手动切换排序）
- ✅ 题型筛选功能（可按单选题、多选题、判断题筛选）

### 考试管理
- ✅ 试卷创建和编辑
- ✅ 试卷题目自由选择（从题库中选择启用题目）
- ✅ 题目分数自定义分配
- ✅ 自动均分功能（支持按总分均分）
- ✅ 试卷总分验证（防止分配分数超过总分）
- ✅ 在线考试（基于服务器时间的倒计时，不受刷新影响）
- ✅ 考试超时自动交卷
- ✅ 题目按类型分组显示（单选题、判断题、多选题）
- ✅ 题目顺序排序（保持原始顺序）
- ✅ 自动评分（支持单选题、多选题、判断题）
- ✅ 防作弊机制（禁止复制/切屏检测）
- ✅ 支持交白卷（自动为未答题创建空答案记录）

### 成绩管理
- ✅ 个人成绩查询
- ✅ 考试记录查看（支持继续未完成的考试）
- ✅ 考试记录删除（普通用户只能删除自己的记录，管理员可以删除所有记录）
- ✅ 错题本功能
- ✅ 成绩统计分析（仪表盘和数据统计页面）
- ✅ 试卷选择功能（学生可选择已发布的试卷进行考试）
- ✅ 考试结果详情查看（包含答案解析）

### 数据统计（管理员）
- ✅ 总体统计（总用户数、总题目数、总试卷数、总考试次数）
- ✅ 试卷统计（试卷列表、综合评估）
- ✅ 用户统计（用户列表、考试记录）
- ✅ 每日统计（考试次数趋势）
- ✅ 分数分布统计

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- Node.js 18+
- MySQL 8.0+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE garbage_exam;
```

2. 执行初始化脚本（包含表结构和测试数据）：
```bash
mysql -u root -p garbage_exam < database/init_all.sql
```

3. 修改后端配置 `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/garbage_exam?...
    username: your_username
    password: your_password
```

### 后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:5173` 启动。

## 默认账号

- 管理员：`admin` / `123456`
- 普通用户：`user1` / `123456`

> 注意：密码已使用 BCrypt 加密，默认密码为 `123456`

## API 接口

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册

### 考试接口

- `GET /paper/published` - 获取已发布的试卷列表
- `POST /api/exam/start/{paperId}` - 开始考试
- `GET /api/exam/continue/{recordId}` - 继续考试
- `POST /api/exam/submit/{recordId}` - 提交考试
- `GET /api/exam/result/{recordId}` - 获取考试结果
- `GET /exam/record/my` - 获取我的考试记录
- `GET /exam/record/my/completed` - 获取我完成的考试记录
- `GET /exam/record/{recordId}` - 获取考试记录详情
- `DELETE /exam/record/{recordId}` - 删除考试记录（普通用户只能删除自己的记录，管理员可以删除所有记录）

### 管理员接口

#### 题目管理
- `GET /admin/question` - 获取题目列表（支持分页、筛选）
- `POST /admin/question` - 创建题目
- `PUT /admin/question/{id}` - 更新题目（管理员可修改任何题目）
- `DELETE /admin/question/{id}` - 删除题目（管理员可删除任何题目）

#### 试卷管理
- `GET /admin/paper` - 获取试卷列表（支持分页）
- `POST /admin/paper` - 创建试卷
- `PUT /admin/paper/{id}` - 更新试卷（管理员可修改任何试卷）
- `DELETE /admin/paper/{id}` - 删除试卷（管理员可删除任何试卷）
- `GET /admin/paper/{id}` - 获取试卷详情

#### 用户管理
- `GET /admin/user` - 获取用户列表（支持分页）
- `GET /admin/user/list` - 获取所有用户列表
- `GET /admin/user/{id}` - 获取用户详情
- `POST /admin/user` - 创建用户
- `PUT /admin/user/{id}` - 更新用户
- `DELETE /admin/user/{id}` - 删除用户
- `GET /admin/user/{id}/records` - 获取用户考试记录

#### 数据统计
- `GET /admin/statistics/overall` - 获取总体统计
- `GET /admin/statistics/daily` - 获取每日统计
- `GET /admin/statistics/score-distribution` - 获取分数分布
- `GET /admin/statistics/paper/list` - 获取试卷统计列表
- `GET /admin/statistics/user/list` - 获取用户统计列表

## 开发说明

### 后端开发

1. 实体类使用 JPA 注解
2. Service 层使用 `@Transactional` 保证事务
3. Controller 层统一返回格式：`{code, message, data}`
4. 使用 JWT 进行身份认证
5. 题目类型支持：`SINGLE_CHOICE`（单选题）、`MULTIPLE_CHOICE`（多选题）、`JUDGMENT`（判断题）
6. 题目选项使用 JSON 格式存储
7. 多选题答案使用逗号分隔（如：`A,B,C`）

### 前端开发

1. 使用 Composition API
2. 使用 Pinia 进行状态管理
3. 使用 Element Plus 组件库
4. 使用 ECharts 进行数据可视化
5. Axios 拦截器处理请求和响应
6. 考试倒计时基于服务器时间（不受客户端时间影响，支持刷新后继续）
7. 题目选择器组件支持按题型筛选、分数设置、自动均分
8. 现代化登录/注册界面（带动画效果）
9. 响应式设计，适配不同屏幕尺寸

## 权限说明

### 管理员权限
- 管理员可以访问所有管理功能（题目管理、试卷管理、用户管理、数据统计）
- **管理员之间可以互相删除或修改对方创建的资源**（题目、试卷）
- 权限由 Spring Security 控制，只有管理员角色可以访问 `/admin/**` 路径

### 普通用户权限
- 只能查看和参加已发布的试卷
- 可以查看自己的考试记录和成绩
- 可以查看错题本

## 数据库设计

### 表结构说明

- **user**: 用户表（支持管理员和普通用户）
- **question**: 题目表（支持单选题、多选题、判断题）
- **exam_paper**: 试卷表
- **exam_paper_question**: 试卷题目关联表（支持自定义分数和排序）
- **exam_record**: 考试记录表（记录考试开始时间、提交时间等）
- **exam_answer**: 考试答案表（记录每道题的答案和得分）
- **wrong_question**: 错题本表（记录用户错题及错误次数）
- **system_config**: 系统配置表

### 数据库特性

- ✅ 完整的外键约束（保证数据完整性）
  - `exam_paper_question` → `exam_paper`, `question`（级联删除）
  - `exam_record` → `user`（级联删除），`exam_paper`（限制删除，但代码中会先删除考试记录）
  - `exam_answer` → `exam_record`, `question`（级联删除）
  - `wrong_question` → `user`, `question`（级联删除）
- ✅ 级联删除策略
  - 删除试卷时：先删除该试卷的所有考试记录（会级联删除答案记录），然后删除试卷题目关联记录（`exam_paper_question`），最后删除试卷
  - 删除用户时：自动删除该用户的所有考试记录和错题记录
  - 删除题目时：自动删除试卷题目关联记录和考试答案记录
  - 删除考试记录时：自动删除该记录的所有答案记录
- ✅ 唯一约束（防止重复数据）
  - `exam_paper_question`: 防止同一题目重复添加到同一试卷（`uk_paper_question`）
  - `exam_answer`: 防止同一题目重复记录答案（`uk_record_question`）
  - `wrong_question`: 防止重复记录错题（`uk_user_question`）
- ✅ 索引优化（提升查询性能）
  - `user`: `idx_username`, `idx_email`
  - `question`: `idx_difficulty`, `idx_type`, `idx_status`, `idx_type_status`, `idx_creator`
  - `exam_paper`: `idx_status`, `idx_creator`, `idx_status_creator`
  - `exam_paper_question`: `idx_paper`, `idx_question`, `idx_paper_sort`
  - `exam_record`: `idx_user`, `idx_paper`, `idx_status`, `idx_user_status`, `idx_user_paper_status`, `idx_created_time`
  - `exam_answer`: `idx_record`, `idx_question`, `idx_record_question`
  - `wrong_question`: `idx_user`, `idx_question`, `idx_user_last_time`
- ✅ 字符集 UTF8MB4（支持emoji等特殊字符）

## 注意事项

1. **生产环境配置**
   - 修改 JWT secret（在 `application.yml` 中配置）
   - 修改数据库密码
   - 建议使用 HTTPS
   - 配置合适的数据库连接池大小

2. **权限管理**
   - 管理员之间可以互相删除或修改对方创建的资源
   - 所有管理员拥有相同的管理权限

3. **考试功能**
   - 考试倒计时基于服务器时间，确保准确性
   - 考试超时会自动交卷
   - 支持刷新后继续考试（倒计时不受影响）
   - 交白卷时会为所有题目创建空答案记录

4. **数据初始化**
   - 数据库初始化脚本 `init_all.sql` 会自动创建测试用户和题目数据
   - 包含2个测试用户（admin/user1）和25道测试题目
   - 包含2套测试试卷：
     - 试卷1：10道题（5道单选题×10分，3道多选题×15分，2道判断题×5分），总分105分，及格分63分
     - 试卷2：15道题（5道单选题×5分，5道多选题×8分，5道判断题×5分），总分90分，及格分54分
   - 试卷的 `total_score` 字段已与实际题目分数总和保持一致

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！
