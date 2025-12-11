<template>
  <div class="question-item">
    <div class="question-header">
      <span class="question-number">第 {{ questionNumber }} 题</span>
      <span class="question-score">（{{ score }}分）</span>
    </div>
    
    <div class="question-content">
      <p class="question-text">{{ question.content }}</p>
      
      <!-- 单选题 -->
      <div v-if="question.type === 'SINGLE_CHOICE'" class="options">
        <el-radio-group 
          v-model="selectedAnswer"
          @change="handleAnswerChange"
        >
          <el-radio
            v-for="(option, key) in question.options"
            :key="key"
            :label="key"
            class="option-item"
          >
            {{ key }}. {{ option }}
          </el-radio>
        </el-radio-group>
      </div>
      
      <!-- 多选题 -->
      <div v-else-if="question.type === 'MULTIPLE_CHOICE'" class="options">
        <div v-if="!hasValidOptions" class="no-options">
          <el-alert type="error" :closable="false">
            <template #title>
              <span>题目选项数据缺失</span>
            </template>
            <template #default>
              <div>题目ID: {{ question.id }}</div>
              <div>选项数据: {{ JSON.stringify(question.options) }}</div>
            </template>
          </el-alert>
        </div>
        <el-checkbox-group 
          v-else
          v-model="selectedAnswers"
          @change="handleMultipleAnswerChange"
        >
          <el-checkbox
            v-for="(option, key) in question.options"
            :key="key"
            :label="key"
            class="option-item"
          >
            {{ key }}. {{ option }}
          </el-checkbox>
        </el-checkbox-group>
      </div>
      
      <!-- 判断题 -->
      <div v-else-if="question.type === 'JUDGMENT'" class="options">
        <el-radio-group 
          v-model="selectedAnswer"
          @change="handleAnswerChange"
        >
          <el-radio label="正确" class="option-item">正确</el-radio>
          <el-radio label="错误" class="option-item">错误</el-radio>
        </el-radio-group>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  question: {
    type: Object,
    required: true
  },
  questionNumber: {
    type: Number,
    required: true
  },
  score: {
    type: Number,
    default: 5
  },
  userAnswer: {
    type: String,
    default: null
  }
})

const emit = defineEmits(['answer'])

const selectedAnswer = ref(props.userAnswer || '')
const selectedAnswers = ref([])

// 检查是否有有效的选项
const hasValidOptions = computed(() => {
  if (props.question.type !== 'MULTIPLE_CHOICE') return true
  if (!props.question.options) return false
  if (typeof props.question.options !== 'object') return false
  const keys = Object.keys(props.question.options)
  return keys.length > 0 && keys.some(key => props.question.options[key] && props.question.options[key].trim() !== '')
})

// 调试：打印多选题数据
if (props.question.type === 'MULTIPLE_CHOICE') {
  console.log('多选题数据:', {
    questionId: props.question.id,
    question: props.question,
    options: props.question.options,
    optionsType: typeof props.question.options,
    optionsIsNull: props.question.options === null,
    optionsIsUndefined: props.question.options === undefined,
    optionsKeys: props.question.options ? Object.keys(props.question.options) : [],
    optionsLength: props.question.options ? Object.keys(props.question.options).length : 0,
    hasValidOptions: hasValidOptions.value
  })
  
  // 如果options为空，尝试从后端数据中查找
  if (!hasValidOptions.value) {
    console.error('多选题选项为空或无效！题目ID:', props.question.id, '选项:', props.question.options)
  }
}

// 初始化多选题答案
if (props.question.type === 'MULTIPLE_CHOICE' && props.userAnswer) {
  try {
    selectedAnswers.value = typeof props.userAnswer === 'string' 
      ? props.userAnswer.split(',').filter(v => v)
      : Array.isArray(props.userAnswer) ? props.userAnswer : []
  } catch (e) {
    selectedAnswers.value = []
  }
}

watch(() => props.userAnswer, (newAnswer) => {
  if (props.question.type === 'MULTIPLE_CHOICE') {
    try {
      selectedAnswers.value = typeof newAnswer === 'string' 
        ? newAnswer.split(',').filter(v => v)
        : Array.isArray(newAnswer) ? newAnswer : []
    } catch (e) {
      selectedAnswers.value = []
    }
  } else {
    selectedAnswer.value = newAnswer || ''
  }
})

const handleAnswerChange = (value) => {
  emit('answer', props.question.id, value)
}

const handleMultipleAnswerChange = (values) => {
  // 多选题答案用逗号分隔
  emit('answer', props.question.id, values.sort().join(','))
}
</script>

<style scoped>
.question-item {
  background: white;
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.question-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e8e8e8;
}

.question-number {
  font-size: 18px;
  font-weight: bold;
  color: #262626;
}

.question-score {
  color: #52c41a;
  margin-left: 10px;
}

.question-text {
  font-size: 16px;
  line-height: 1.8;
  color: #262626;
  margin-bottom: 20px;
}

.options {
  margin-top: 20px;
}

.option-item {
  display: block;
  margin-bottom: 15px;
  font-size: 15px;
  line-height: 1.6;
}
</style>

