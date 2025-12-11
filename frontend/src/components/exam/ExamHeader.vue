<template>
  <div class="exam-header" :class="headerClass">
    <div class="header-left">
      <h2>{{ title }}</h2>
    </div>
    <div class="header-right">
      <div class="timer" :class="timerClass">
        <el-icon><Timer /></el-icon>
        <span class="time-text">{{ formatTime(remainingTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  duration: {
    type: Number,
    required: true
  },
  startTime: {
    type: Number,
    default: null
  },
  recordId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['time-up', 'warning'])

// 初始化剩余时间：优先使用传入的startTime，否则从本地存储恢复，最后使用duration
const initializeRemainingTime = () => {
  if (props.startTime !== null && props.startTime !== undefined) {
    return props.startTime
  }
  
  // 尝试从本地存储恢复（基于服务器开始时间重新计算，不依赖本地存储的剩余时间）
  if (props.recordId) {
    const savedStartTime = localStorage.getItem(`exam_start_${props.recordId}`)
    const savedDuration = localStorage.getItem(`exam_duration_${props.recordId}`)
    
    if (savedStartTime && savedDuration) {
      const startTime = new Date(savedStartTime).getTime()
      const now = Date.now()
      const elapsedSeconds = Math.floor((now - startTime) / 1000)
      const totalSeconds = parseInt(savedDuration) * 60
      const remaining = Math.max(0, totalSeconds - elapsedSeconds)
      return remaining
    }
  }
  
  return props.duration * 60
}

const remainingTime = ref(initializeRemainingTime())
let timer = null
let warningShown = { fiveMin: false, oneMin: false, thirtySec: false }

const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

// 计算样式类
const timerClass = computed(() => {
  const minutes = Math.floor(remainingTime.value / 60)
  if (remainingTime.value <= 30) {
    return 'danger'
  } else if (remainingTime.value <= 60) {
    return 'warning'
  } else if (remainingTime.value <= 300) {
    return 'warning'
  }
  return ''
})

const headerClass = computed(() => {
  if (remainingTime.value <= 30) {
    return 'danger'
  } else if (remainingTime.value <= 60) {
    return 'warning'
  }
  return ''
})

const startTimer = () => {
  timer = setInterval(() => {
    // 始终基于服务器开始时间重新计算剩余时间（避免客户端时间不准确和刷新影响）
    if (props.recordId) {
      const savedStartTime = localStorage.getItem(`exam_start_${props.recordId}`)
      const savedDuration = localStorage.getItem(`exam_duration_${props.recordId}`)
      
      if (savedStartTime && savedDuration) {
        const startTime = new Date(savedStartTime).getTime()
        const now = Date.now()
        const elapsedSeconds = Math.floor((now - startTime) / 1000)
        const totalSeconds = parseInt(savedDuration) * 60
        const calculatedRemaining = Math.max(0, totalSeconds - elapsedSeconds)
        
        // 直接使用计算出的剩余时间，确保准确性
        remainingTime.value = calculatedRemaining
      } else {
        remainingTime.value--
      }
    } else {
      remainingTime.value--
    }
    
    // 时间提醒
    const minutes = Math.floor(remainingTime.value / 60)
    const seconds = remainingTime.value % 60
    
    // 剩余5分钟提醒
    if (remainingTime.value <= 300 && remainingTime.value > 60 && !warningShown.fiveMin) {
      warningShown.fiveMin = true
      emit('warning', '5分钟')
      ElMessage.warning('考试剩余时间不足5分钟，请抓紧时间答题！')
    }
    
    // 剩余1分钟提醒
    if (remainingTime.value <= 60 && remainingTime.value > 30 && !warningShown.oneMin) {
      warningShown.oneMin = true
      emit('warning', '1分钟')
      ElMessage.warning('考试剩余时间不足1分钟，请尽快提交！')
    }
    
    // 剩余30秒提醒
    if (remainingTime.value <= 30 && remainingTime.value > 0 && !warningShown.thirtySec) {
      warningShown.thirtySec = true
      emit('warning', '30秒')
      ElMessage.error('考试剩余时间不足30秒，系统即将自动交卷！')
    }
    
    if (remainingTime.value <= 0) {
      clearInterval(timer)
      // 清除本地存储
      if (props.recordId) {
        localStorage.removeItem(`exam_start_${props.recordId}`)
        localStorage.removeItem(`exam_duration_${props.recordId}`)
        localStorage.removeItem(`exam_remaining_${props.recordId}`)
      }
      emit('time-up')
    }
  }, 1000)
}

watch(() => props.startTime, (newStartTime) => {
  if (newStartTime !== null && newStartTime !== undefined) {
    remainingTime.value = newStartTime
    // 重置警告状态
    warningShown = { fiveMin: false, oneMin: false, thirtySec: false }
  }
})

watch(() => props.duration, (newDuration) => {
  // 只有在没有startTime时才使用duration
  if (props.startTime === null || props.startTime === undefined) {
    remainingTime.value = newDuration * 60
  }
})

onMounted(() => {
  startTimer()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left h2 {
  margin: 0;
  color: #262626;
}

.timer {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #ff4d4f;
  transition: all 0.3s;
}

.timer.warning {
  color: #faad14;
  animation: pulse 2s infinite;
}

.timer.danger {
  color: #ff4d4f;
  animation: pulse 1s infinite;
}

.exam-header.warning {
  background: #fffbe6;
  border-bottom-color: #faad14;
}

.exam-header.danger {
  background: #fff1f0;
  border-bottom-color: #ff4d4f;
}

.time-text {
  font-family: 'Courier New', monospace;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}
</style>

