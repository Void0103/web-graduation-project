<template>
  <div class="exam-container">
    <!-- 考试头部 -->
    <ExamHeader 
      :title="paper.title"
      :duration="paper.duration"
      :start-time="remainingTime"
      :record-id="recordId"
      @time-up="autoSubmit"
      @warning="handleTimeWarning"
    />
    
    <!-- 题目区域 -->
    <div class="question-area">
      <div class="question-nav">
        <!-- 按题型分类显示，但保持题目原始顺序 -->
        <div v-for="(group, typeKey) in questionsByType" :key="typeKey" class="question-type-group">
          <div class="type-header">
            <el-tag :type="getTypeTagType(typeKey)" size="small">
              {{ getTypeText(typeKey) }}
            </el-tag>
            <span class="type-count">({{ group.length }}题)</span>
          </div>
          <div class="type-questions">
            <div 
              v-for="q in group" 
              :key="q.id"
              class="nav-item"
              :class="{ 
                'current': currentQuestion && currentQuestion.id === q.id,
                'answered': answers[q.id] !== undefined 
              }"
              @click="goToQuestionByGlobalIndex(q.id)"
            >
              {{ getQuestionNumber(q.id) }}
            </div>
          </div>
        </div>
      </div>
      
      <div class="question-content">
        <div v-if="currentQuestion" class="question-type-badge">
          <el-tag :type="getTypeTagType(currentQuestion.type)" size="small">
            {{ getTypeText(currentQuestion.type) }}
          </el-tag>
        </div>
        <QuestionItem
          v-if="currentQuestion"
          :question="currentQuestion"
          :question-number="getQuestionNumber(currentQuestion.id)"
          :score="currentQuestion.score"
          :user-answer="answers[currentQuestion.id]"
          @answer="onAnswer"
        />
        
        <div class="question-actions">
          <el-button @click="prevQuestion" :disabled="currentIndex === 0">
            上一题
          </el-button>
          <el-button 
            @click="nextQuestion" 
            :disabled="currentIndex === questions.length - 1"
          >
            下一题
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 交卷按钮 -->
    <div class="submit-area">
      <el-button type="primary" size="large" @click="submitExam">
        交卷 (已答 {{ answeredCount }}/{{ questions.length }})
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import ExamHeader from '@/components/exam/ExamHeader.vue'
import QuestionItem from '@/components/exam/QuestionItem.vue'
import { submitExamApi, startExam, continueExam } from '@/api/exam'

const router = useRouter()
const route = useRoute()

// 状态管理
const paper = ref({})
const questions = ref([])
const currentIndex = ref(0)
const answers = ref({})
const recordId = ref(null)
const remainingTime = ref(null) // 剩余时间（秒）

// 计算属性
const currentQuestion = computed(() => questions.value[currentIndex.value])
const answeredCount = computed(() => Object.keys(answers.value).length)

// 按题型分组，每个题型组内按sort排序
const questionsByType = computed(() => {
  const grouped = {}
  // 先按题型分组
  questions.value.forEach(q => {
    const type = q.type || 'UNKNOWN'
    if (!grouped[type]) {
      grouped[type] = []
    }
    grouped[type].push(q)
  })
  
  // 每个题型组内按sort排序
  Object.keys(grouped).forEach(type => {
    grouped[type].sort((a, b) => {
      const sortA = a.sort || 0
      const sortB = b.sort || 0
      return sortA - sortB
    })
  })
  
  // 按题型顺序返回：单选题、判断题、多选题
  const orderedGroup = {}
  const typeOrder = ['SINGLE_CHOICE', 'JUDGMENT', 'MULTIPLE_CHOICE']
  typeOrder.forEach(type => {
    if (grouped[type]) {
      orderedGroup[type] = grouped[type]
    }
  })
  // 添加其他未定义的题型
  Object.keys(grouped).forEach(type => {
    if (!typeOrder.includes(type)) {
      orderedGroup[type] = grouped[type]
    }
  })
  
  return orderedGroup
})

// 获取题目编号（全局编号）
const getQuestionNumber = (questionId) => {
  const index = questions.value.findIndex(q => q.id === questionId)
  return index + 1
}

// 初始化考试
onMounted(async () => {
  try {
    let response
    // 判断是开始新考试还是继续考试
    if (route.name === 'ContinueExam') {
      const recordIdParam = route.params.recordId
      response = await continueExam(recordIdParam)
      recordId.value = Number(recordIdParam)
    } else {
      const paperId = route.params.paperId
      response = await startExam(paperId)
      recordId.value = response.data.recordId
    }
    
    const data = response.data
    
    // 计算剩余时间（基于服务器返回的开始时间，确保不受客户端时间影响）
    if (data.startTime && data.duration) {
      const startTime = new Date(data.startTime).getTime()
      const now = Date.now()
      const elapsedSeconds = Math.floor((now - startTime) / 1000)
      const totalSeconds = data.duration * 60
      remainingTime.value = Math.max(0, totalSeconds - elapsedSeconds)
      
      // 保存开始时间和时长到本地存储，用于刷新后恢复（不保存剩余时间，每次都重新计算）
      localStorage.setItem(`exam_start_${recordId.value}`, data.startTime)
      localStorage.setItem(`exam_duration_${recordId.value}`, data.duration.toString())
      
      // 如果时间已到，立即自动交卷
      if (remainingTime.value <= 0) {
        autoSubmit()
        return
      }
    } else {
      remainingTime.value = data.duration * 60
    }
    
    paper.value = {
      title: data.title,
      duration: data.duration
    }
    // 按题型分组排序：先单选题，再判断题，最后多选题，每个题型组内按sort排序
    const sortedQuestions = [...data.questions]
    const typeOrder = ['SINGLE_CHOICE', 'JUDGMENT', 'MULTIPLE_CHOICE']
    
    // 先按题型分组
    const grouped = {}
    sortedQuestions.forEach(q => {
      const type = q.type || 'UNKNOWN'
      if (!grouped[type]) {
        grouped[type] = []
      }
      grouped[type].push(q)
    })
    
    // 每个题型组内按sort排序
    Object.keys(grouped).forEach(type => {
      grouped[type].sort((a, b) => {
        const sortA = a.sort || 0
        const sortB = b.sort || 0
        return sortA - sortB
      })
    })
    
    // 按题型顺序重新组合题目数组
    const orderedQuestions = []
    typeOrder.forEach(type => {
      if (grouped[type]) {
        orderedQuestions.push(...grouped[type])
      }
    })
    // 添加其他未定义的题型
    Object.keys(grouped).forEach(type => {
      if (!typeOrder.includes(type)) {
        orderedQuestions.push(...grouped[type])
      }
    })
    
    questions.value = orderedQuestions
    
    // 从本地存储恢复答案
    const savedAnswers = localStorage.getItem(`exam_${recordId.value}`)
    if (savedAnswers) {
      answers.value = JSON.parse(savedAnswers)
    }
    
    // 开启防作弊检测
    startAntiCheatDetection()
  } catch (error) {
    const errorMessage = error.message || error.response?.data?.message || '未知错误'
    ElMessage.error('加载考试失败：' + errorMessage)
    
    // 如果是考试时间已到，跳转到记录列表
    if (errorMessage.includes('考试时间已到') || errorMessage.includes('已自动交卷')) {
      // 清除本地存储
      if (recordId.value) {
        localStorage.removeItem(`exam_${recordId.value}`)
        localStorage.removeItem(`exam_start_${recordId.value}`)
        localStorage.removeItem(`exam_duration_${recordId.value}`)
        localStorage.removeItem(`exam_remaining_${recordId.value}`)
      }
      router.push('/records')
    } else {
      router.push('/')
    }
  }
})

// 答题处理
const onAnswer = (questionId, answer) => {
  answers.value[questionId] = answer
  // 自动保存答案到本地存储
  localStorage.setItem(`exam_${recordId.value}`, JSON.stringify(answers.value))
}

// 交卷处理
const submitExam = async () => {
  if (answeredCount.value < questions.value.length) {
    try {
      await ElMessageBox.confirm(
        `还有${questions.value.length - answeredCount.value}题未作答，确定要交卷吗？`,
        '提示',
        { type: 'warning' }
      )
    } catch {
      return
    }
  }
  
  try {
    const answerList = Object.entries(answers.value).map(([questionId, answer]) => ({
      questionId: Number(questionId),
      userAnswer: answer
    }))
    
    const response = await submitExamApi(recordId.value, answerList)
    
    // 清除所有相关本地存储
    localStorage.removeItem(`exam_${recordId.value}`)
    localStorage.removeItem(`exam_start_${recordId.value}`)
    localStorage.removeItem(`exam_duration_${recordId.value}`)
    localStorage.removeItem(`exam_remaining_${recordId.value}`)
    
    router.push({
      name: 'ExamResult',
      params: { recordId: recordId.value }
    })
  } catch (error) {
    ElMessage.error('交卷失败：' + (error.message || '未知错误'))
  }
}

// 自动交卷（时间到）
const autoSubmit = async () => {
  try {
    // 直接提交，不显示确认框
    const answerList = Object.entries(answers.value).map(([questionId, answer]) => ({
      questionId: Number(questionId),
      userAnswer: answer
    }))
    
    await submitExamApi(recordId.value, answerList)
    
    // 清除本地存储
    localStorage.removeItem(`exam_${recordId.value}`)
    localStorage.removeItem(`exam_start_${recordId.value}`)
    localStorage.removeItem(`exam_duration_${recordId.value}`)
    localStorage.removeItem(`exam_remaining_${recordId.value}`)
    
    ElMessage.success('考试时间到，系统已自动交卷')
    
    router.push({
      name: 'ExamResult',
      params: { recordId: recordId.value }
    })
  } catch (error) {
    // 如果提交失败，可能是后端已经自动提交了
    ElMessage.error('交卷失败：' + (error.message || '未知错误'))
    // 清除本地存储并跳转
    localStorage.removeItem(`exam_${recordId.value}`)
    localStorage.removeItem(`exam_start_${recordId.value}`)
    localStorage.removeItem(`exam_duration_${recordId.value}`)
    localStorage.removeItem(`exam_remaining_${recordId.value}`)
    router.push('/')
  }
}

// 防作弊检测
const startAntiCheatDetection = () => {
  // 检测切屏
  document.addEventListener('visibilitychange', () => {
    if (document.hidden) {
      console.warn('检测到切屏行为')
      // 可以记录切屏次数，超过限制强制交卷
    }
  })
  
  // 禁止右键和复制
  document.addEventListener('contextmenu', e => e.preventDefault())
  document.addEventListener('copy', e => e.preventDefault())
  document.addEventListener('selectstart', e => e.preventDefault())
}

// 题目导航
const goToQuestion = (index) => {
  currentIndex.value = index
}

// 通过题目ID跳转到题目（用于分组导航）
const goToQuestionByGlobalIndex = (questionId) => {
  const index = questions.value.findIndex(q => q.id === questionId)
  if (index !== -1) {
    currentIndex.value = index
  }
}


// 获取题型文本
const getTypeText = (type) => {
  if (type === 'SINGLE_CHOICE') return '单选题'
  if (type === 'MULTIPLE_CHOICE') return '多选题'
  if (type === 'JUDGMENT') return '判断题'
  return type || '未知'
}

// 获取题型标签类型
const getTypeTagType = (type) => {
  if (type === 'SINGLE_CHOICE') return 'primary'
  if (type === 'MULTIPLE_CHOICE') return 'success'
  if (type === 'JUDGMENT') return 'warning'
  return 'info'
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

onUnmounted(() => {
  // 清理事件监听
  document.removeEventListener('contextmenu', e => e.preventDefault())
  document.removeEventListener('copy', e => e.preventDefault())
  document.removeEventListener('selectstart', e => e.preventDefault())
})
</script>

<style scoped>
.exam-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.question-area {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  display: flex;
  gap: 30px;
}

.question-nav {
  width: 240px;
  max-height: calc(100vh - 200px);
  overflow-y: auto;
  padding-right: 10px;
}

.question-type-group {
  margin-bottom: 20px;
}

.type-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-weight: 600;
  font-size: 14px;
}

.type-count {
  color: #909399;
  font-size: 12px;
}

.type-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.nav-item {
  width: 36px;
  height: 36px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.nav-item:hover {
  border-color: #409eff;
}

.nav-item.current {
  border-color: #409eff;
  background-color: #409eff;
  color: white;
}

.nav-item.answered {
  background-color: #f0f9ff;
  border-color: #c6e2ff;
}

.question-content {
  flex: 1;
}

.question-type-badge {
  margin-bottom: 10px;
}

.question-actions {
  margin-top: 30px;
  display: flex;
  justify-content: space-between;
}

.submit-area {
  max-width: 1200px;
  margin: 40px auto;
  padding: 0 20px;
  text-align: center;
}
</style>

