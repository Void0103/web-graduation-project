<template>
  <div class="result-container">
    <el-skeleton v-if="loading" rows="6" animated />

    <el-alert
      v-else-if="errorMessage"
      type="error"
      :closable="false"
      class="result-alert"
      show-icon
      :title="errorMessage"
    />

    <el-card v-else-if="result" class="result-card">
      <template #header>
        <div class="card-header">
          <h2>考试结果</h2>
        </div>
      </template>
      
      <div class="result-summary">
        <div class="score-display" :class="{ 'passed': result.passed, 'failed': !result.passed }">
          <div class="score-number">{{ result.totalScore }}</div>
          <div class="score-label">总分</div>
        </div>
        
        <div class="statistics">
          <div class="stat-item">
            <div class="stat-value correct">{{ result.correctCount }}</div>
            <div class="stat-label">正确</div>
          </div>
          <div class="stat-item">
            <div class="stat-value wrong">{{ result.wrongCount }}</div>
            <div class="stat-label">错误</div>
          </div>
        </div>
        
        <div class="result-status">
          <el-tag :type="result.passed ? 'success' : 'danger'" size="large">
            {{ result.passed ? '及格' : '不及格' }}
          </el-tag>
        </div>
      </div>
      
      <div class="answer-details">
        <h3>答题详情</h3>
        <div 
          v-for="(answer, index) in result.answers" 
          :key="answer.questionId"
          class="answer-item"
        >
          <div class="answer-header">
            <span class="question-num">第 {{ index + 1 }} 题</span>
            <el-tag :type="answer.isCorrect ? 'success' : 'danger'" size="small">
              {{ answer.isCorrect ? '正确' : '错误' }}
            </el-tag>
            <span class="answer-score">得分：{{ answer.score }}分</span>
          </div>
          <div class="answer-content">
            <p class="question-text">{{ answer.content }}</p>
            <div class="answer-comparison">
              <div class="answer-row">
                <span class="label">您的答案：</span>
                <span :class="{ 'correct-answer': answer.isCorrect, 'wrong-answer': !answer.isCorrect }">
                  {{ answer.userAnswer }}
                </span>
              </div>
              <div class="answer-row" v-if="!answer.isCorrect">
                <span class="label">正确答案：</span>
                <span class="correct-answer">{{ answer.correctAnswer }}</span>
              </div>
            </div>
            <div class="answer-analysis" v-if="answer.analysis">
              <p><strong>解析：</strong>{{ answer.analysis }}</p>
            </div>
          </div>
        </div>
      </div>
      
      <div class="result-actions">
        <el-button @click="$router.push('/')">返回首页</el-button>
        <el-button type="primary" @click="viewWrongQuestions">查看错题</el-button>
      </div>
    </el-card>

    <div v-else class="empty-state">
      <el-empty description="暂无考试结果">
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getExamResult } from '@/api/exam'

const router = useRouter()
const route = useRoute()

const result = ref(null)
const loading = ref(true)
const errorMessage = ref('')

const fetchResult = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const recordId = route.params.recordId
    const response = await getExamResult(recordId)
    result.value = response.data
  } catch (error) {
    errorMessage.value = error.response?.data?.message || error.message || '获取考试结果失败'
    ElMessage.error(errorMessage.value)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!route.params.recordId) {
    router.push('/')
    return
  }
  fetchResult()
})

const viewWrongQuestions = () => {
  // 跳转到错题本页面（需要实现）
  router.push('/wrong-questions')
}
</script>

<style scoped>
.result-container {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 20px;
}

.result-alert {
  margin-bottom: 20px;
}

.result-card {
  background: white;
}

.card-header {
  text-align: center;
}

.result-summary {
  text-align: center;
  padding: 40px 0;
  border-bottom: 1px solid #e8e8e8;
  margin-bottom: 30px;
}

.score-display {
  margin-bottom: 30px;
}

.score-number {
  font-size: 72px;
  font-weight: bold;
  line-height: 1;
}

.score-display.passed .score-number {
  color: #52c41a;
}

.score-display.failed .score-number {
  color: #ff4d4f;
}

.score-label {
  font-size: 18px;
  color: #595959;
  margin-top: 10px;
}

.statistics {
  display: flex;
  justify-content: center;
  gap: 60px;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  line-height: 1;
}

.stat-value.correct {
  color: #52c41a;
}

.stat-value.wrong {
  color: #ff4d4f;
}

.stat-label {
  font-size: 14px;
  color: #595959;
  margin-top: 8px;
}

.result-status {
  margin-top: 20px;
}

.answer-details {
  margin-bottom: 30px;
}

.answer-details h3 {
  margin-bottom: 20px;
  color: #262626;
}

.answer-item {
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  background: #fafafa;
}

.answer-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e8e8e8;
}

.question-num {
  font-weight: bold;
  color: #262626;
}

.answer-score {
  margin-left: auto;
  color: #595959;
}

.question-text {
  font-size: 15px;
  line-height: 1.8;
  color: #262626;
  margin-bottom: 15px;
}

.answer-comparison {
  margin-bottom: 15px;
}

.answer-row {
  margin-bottom: 8px;
  font-size: 14px;
}

.label {
  color: #595959;
  margin-right: 8px;
}

.correct-answer {
  color: #52c41a;
  font-weight: bold;
}

.wrong-answer {
  color: #ff4d4f;
  font-weight: bold;
}

.answer-analysis {
  padding: 15px;
  background: white;
  border-radius: 4px;
  border-left: 3px solid #1890ff;
}

.answer-analysis p {
  margin: 0;
  line-height: 1.8;
  color: #262626;
}

.result-actions {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.empty-state {
  margin-top: 40px;
}
</style>

