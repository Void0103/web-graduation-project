<template>
  <div class="wrong-questions">
    <el-page-header @back="$router.push('/')">
      <template #content>
        <span class="text-large font-600">我的错题本</span>
      </template>
    </el-page-header>
    
    <div class="actions" v-if="questions.length > 0">
      <el-button type="danger" @click="handleClear">清空错题本</el-button>
    </div>
    
    <div v-if="loading" class="loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>加载中...</span>
    </div>
    
    <div v-else-if="questions.length === 0" class="empty">
      <el-empty description="暂无错题" />
    </div>
    
    <div v-else class="questions-list">
      <el-card v-for="(question, index) in questions" :key="question.id" class="question-card">
        <template #header>
          <div class="question-header">
            <span>第 {{ index + 1 }} 题</span>
            <el-button type="danger" size="small" @click="handleRemove(question.id)">移除</el-button>
          </div>
        </template>
        <div class="question-content">
          <p class="question-text">{{ question.content }}</p>
          
          <div v-if="question.type === 'SINGLE_CHOICE'" class="options">
            <div v-for="(option, key) in question.options" :key="key" class="option-item">
              {{ key }}. {{ option }}
            </div>
          </div>
          
          <div class="answer-section">
            <p><strong>正确答案：</strong><span class="correct-answer">{{ question.answer }}</span></p>
            <p v-if="question.analysis"><strong>解析：</strong>{{ question.analysis }}</p>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWrongQuestions, removeWrongQuestion, clearWrongQuestions } from '@/api/wrongQuestion'

const questions = ref([])
const loading = ref(false)

const fetchQuestions = async () => {
  loading.value = true
  try {
    const response = await getWrongQuestions()
    questions.value = response.data
  } catch (error) {
    ElMessage.error('获取错题列表失败')
  } finally {
    loading.value = false
  }
}

const handleRemove = async (questionId) => {
  try {
    await ElMessageBox.confirm('确定要从错题本中移除这道题吗？', '提示', {
      type: 'warning'
    })
    await removeWrongQuestion(questionId)
    ElMessage.success('已移除')
    fetchQuestions()
  } catch {
    // 用户取消
  }
}

const handleClear = async () => {
  try {
    await ElMessageBox.confirm('确定要清空错题本吗？此操作不可恢复！', '警告', {
      type: 'warning'
    })
    await clearWrongQuestions()
    ElMessage.success('错题本已清空')
    fetchQuestions()
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  fetchQuestions()
})
</script>

<style scoped>
.wrong-questions {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.actions {
  margin: 20px 0;
  text-align: right;
}

.loading {
  text-align: center;
  padding: 40px;
}

.empty {
  margin-top: 40px;
}

.questions-list {
  margin-top: 20px;
}

.question-card {
  margin-bottom: 20px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-text {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 15px;
}

.options {
  margin: 15px 0;
}

.option-item {
  padding: 8px 0;
  font-size: 14px;
}

.answer-section {
  margin-top: 20px;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 4px;
}

.correct-answer {
  color: #52c41a;
  font-weight: bold;
}
</style>

