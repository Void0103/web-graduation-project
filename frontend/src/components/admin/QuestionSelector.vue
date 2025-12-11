<template>
  <el-dialog v-model="visible" title="选择题目" width="900px" @close="handleClose">
    <div class="question-selector">
      <!-- 筛选条件 -->
      <div class="filter-bar">
        <el-select v-model="filterType" placeholder="选择题型" clearable style="width: 150px">
          <el-option label="单选题" value="SINGLE_CHOICE" />
          <el-option label="多选题" value="MULTIPLE_CHOICE" />
          <el-option label="判断题" value="JUDGMENT" />
        </el-select>
        <el-button type="primary" @click="handleFilter" style="margin-left: 10px">筛选</el-button>
      </div>
      
      <!-- 题目列表 -->
      <div class="question-list">
        <el-table
          ref="questionTableRef"
          :data="filteredQuestions"
          max-height="400px"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
          <el-table-column prop="type" label="题型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTagType(row.type)">
                {{ getTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="difficulty" label="难度" width="100">
            <template #default="{ row }">
              <el-rate v-model="row.difficulty" disabled show-score />
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 已选题目和分数设置 -->
      <div class="selected-questions" v-if="selectedQuestions.length > 0">
        <h4>已选题目 ({{ selectedQuestions.length }}) - 请设置每题分数</h4>
        <el-table :data="selectedQuestionsWithScore" border max-height="300px">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="content" label="题目内容" show-overflow-tooltip min-width="200" />
          <el-table-column prop="type" label="题型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTagType(row.type)" size="small">
                {{ getTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="分数" width="150">
            <template #default="{ row }">
              <el-input-number
                v-model="row.score"
                :min="1"
                :max="props.totalScore"
                size="small"
                :precision="0"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button
                type="danger"
                size="small"
                @click="removeQuestion(row.id)"
              >
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="score-summary" style="margin-top: 10px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
          <span>已分配分数：{{ totalAssignedScore }} / {{ props.totalScore }}</span>
              <el-button
                v-if="selectedQuestions.length > 0"
                type="text"
                size="small"
                @click="autoDistributeScore"
                style="margin-left: 10px"
              >
                自动均分总分
              </el-button>
        </div>
      </div>
    </div>
    
    <template #footer>
      <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
        <div>
          <span v-if="selectedQuestions.length > 0">
            已选 {{ selectedQuestions.length }} 题，总分：{{ totalAssignedScore }} / {{ props.totalScore }}
          </span>
        </div>
        <div>
          <el-button @click="handleClose">取消</el-button>
          <el-button type="primary" @click="handleConfirm" :disabled="selectedQuestions.length === 0">
            确定
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getQuestions } from '@/api/admin'

const props = defineProps({
  modelValue: Boolean,
  selectedQuestionIds: {
    type: Array,
    default: () => []
  },
  totalScore: {
    type: Number,
    default: 100
  },
  existingQuestions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const allQuestions = ref([])
const filteredQuestions = ref([])
const filterType = ref(null)
const selectedQuestions = ref([])
const tableSelection = ref([])
const questionTableRef = ref(null)

// 已选题目带分数
const selectedQuestionsWithScore = computed(() => {
  return selectedQuestions.value.map(q => {
    // 如果已有分数（编辑时），使用已有分数，否则使用默认均分
    const existing = props.existingQuestions.find(eq => eq.questionId === q.id)
    const defaultScore = existing?.score || Math.round(props.totalScore / selectedQuestions.value.length)
    return {
      ...q,
      score: q.score || defaultScore
    }
  })
})

// 计算已分配的总分数
const totalAssignedScore = computed(() => {
  return selectedQuestionsWithScore.value.reduce((sum, q) => sum + (q.score || 0), 0)
})

// 自动均分总分
const autoDistributeScore = () => {
  if (selectedQuestions.value.length === 0) {
    ElMessage.warning('请先选择题目')
    return
  }
  
  // 直接平均分配总分，而不是加在现有分数上
  const scorePerQuestion = Math.floor(props.totalScore / selectedQuestions.value.length)
  const remainder = props.totalScore % selectedQuestions.value.length
  
  selectedQuestions.value.forEach((q, index) => {
    q.score = scorePerQuestion + (index < remainder ? 1 : 0)
  })
  
  ElMessage.success('已自动均分总分')
}

// 加载题目
const loadQuestions = async () => {
  try {
    const response = await getQuestions()
    let questions = response.data || []
    
    // 保存所有题目到 allQuestions（用于后续恢复选中状态）
    allQuestions.value = questions
    
    // 只显示启用的题目
    questions = questions.filter(q => q.status === 1 || q.status === '1')
    
    // 按题型筛选
    if (filterType.value) {
      questions = questions.filter(q => q.type === filterType.value)
    }
    
    filteredQuestions.value = questions
    
    // 等待 DOM 更新后设置选中状态
    await nextTick()
    
    // 根据 props.selectedQuestionIds 恢复已选中的题目
    if (props.selectedQuestionIds && props.selectedQuestionIds.length > 0) {
      // 从所有题目中找到已选中的题目
      const selectedQs = allQuestions.value.filter(q => 
        props.selectedQuestionIds.includes(q.id) && (q.status === 1 || q.status === '1')
      )
      selectedQuestions.value = selectedQs
      
      // 在表格中选中这些题目
      if (questionTableRef.value) {
        // 先清空所有选择
        questionTableRef.value.clearSelection()
        
        // 然后选中匹配的题目
        filteredQuestions.value.forEach(q => {
          if (props.selectedQuestionIds.includes(q.id)) {
            questionTableRef.value.toggleRowSelection(q, true)
          }
        })
      }
    } else {
      // 如果没有传入已选题目ID，清空选择
      selectedQuestions.value = []
      if (questionTableRef.value) {
        questionTableRef.value.clearSelection()
      }
    }
  } catch (error) {
    console.error('加载题目失败:', error)
    ElMessage.error('加载题目失败')
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  tableSelection.value = selection
  
  // 更新已选题目列表
  const selectedIds = selection.map(q => q.id)
  selectedQuestions.value = selectedQuestions.value.filter(q => selectedIds.includes(q.id))
  
  // 添加新选中的题目
  selection.forEach(q => {
    if (!selectedQuestions.value.find(sq => sq.id === q.id)) {
      selectedQuestions.value.push(q)
    }
  })
}

// 移除题目
const removeQuestion = (questionId) => {
  selectedQuestions.value = selectedQuestions.value.filter(q => q.id !== questionId)
  tableSelection.value = tableSelection.value.filter(q => q.id !== questionId)
  
  // 同时取消表格中的选中状态
  if (questionTableRef.value) {
    const row = filteredQuestions.value.find(q => q.id === questionId)
    if (row) {
      questionTableRef.value.toggleRowSelection(row, false)
    }
  }
}

// 确认选择
const handleConfirm = () => {
  if (selectedQuestions.value.length === 0) {
    ElMessage.warning('请至少选择一道题目')
    return
  }
  
  // 移除总分验证，允许超过总分
  // 返回包含题目和分数的数据
  const result = selectedQuestionsWithScore.value.map((q, index) => ({
    question: {
      id: q.id,
      content: q.content,
      type: q.type
    },
    score: q.score || Math.round(props.totalScore / selectedQuestions.value.length),
    sort: index
  }))
  
  emit('confirm', result)
  visible.value = false
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
}

// 筛选处理
const handleFilter = async () => {
  // 保存当前已选中的题目ID
  const currentSelectedIds = selectedQuestions.value.map(q => q.id)
  
  // 重新加载并筛选题目
  await loadQuestions()
  
  // 恢复选中状态（如果筛选后的列表中还包含这些题目）
  if (currentSelectedIds.length > 0 && questionTableRef.value) {
    await nextTick()
    filteredQuestions.value.forEach(q => {
      if (currentSelectedIds.includes(q.id)) {
        questionTableRef.value.toggleRowSelection(q, true)
      }
    })
  }
}

// 打开对话框时加载数据
watch(visible, (val) => {
  if (val) {
    // 重置筛选条件
    filterType.value = null
    // 加载题目（会自动根据 selectedQuestionIds 设置选中状态）
    loadQuestions()
  }
})

// 题型显示辅助函数
const getTypeText = (type) => {
  if (type === 'SINGLE_CHOICE') return '单选题'
  if (type === 'MULTIPLE_CHOICE') return '多选题'
  if (type === 'JUDGMENT') return '判断题'
  return '未知'
}

const getTypeTagType = (type) => {
  if (type === 'SINGLE_CHOICE') return ''
  if (type === 'MULTIPLE_CHOICE') return 'success'
  if (type === 'JUDGMENT') return 'warning'
  return 'info'
}
</script>

<style scoped>
.question-selector {
  padding: 10px 0;
}

.filter-bar {
  margin-bottom: 20px;
}

.question-list {
  margin-bottom: 20px;
}

.selected-questions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.selected-questions h4 {
  margin-bottom: 10px;
}

.selected-list {
  max-height: 150px;
  overflow-y: auto;
}
</style>

