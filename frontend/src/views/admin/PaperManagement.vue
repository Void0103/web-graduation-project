<template>
  <div class="paper-management">
    <div class="header">
      <h2>试卷管理</h2>
      <el-button type="primary" @click="handleCreate">创建试卷</el-button>
    </div>
    
    <el-table :data="papers" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="试卷标题" />
      <el-table-column prop="totalScore" label="总分" width="100" />
      <el-table-column prop="passScore" label="及格分" width="100" />
      <el-table-column prop="duration" label="时长(分钟)" width="120" />
      <el-table-column prop="questionCount" label="题目数" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 试卷编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="试卷标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="总分">
          <el-input-number v-model="form.totalScore" :min="1" />
        </el-form-item>
        <el-form-item label="及格分">
          <el-input-number v-model="form.passScore" :min="0" />
        </el-form-item>
        <el-form-item label="考试时长(分钟)">
          <el-input-number v-model="form.duration" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目管理">
          <el-button type="primary" @click="showQuestionSelector = true">
            选择题目 (已选{{ form.questions.length }}题)
          </el-button>
          <div v-if="form.questions.length > 0" class="selected-questions-preview">
            <el-table :data="form.questions" border style="margin-top: 10px">
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="questionContent" label="题目内容" show-overflow-tooltip />
              <el-table-column label="分数" width="150">
                <template #default="{ row, $index }">
                  <el-input-number
                    v-model="row.score"
                    :min="1"
                    :max="form.totalScore"
                    size="small"
                    @change="updateTotalScore"
                  />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="{ $index }">
                  <el-button
                    type="danger"
                    size="small"
                    @click="removeQuestionFromPaper($index)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="score-summary" style="margin-top: 10px">
              <span :style="{ color: totalAssignedScore > form.totalScore ? '#f56c6c' : '' }">
                已分配分数：{{ totalAssignedScore }} / {{ form.totalScore }}
              </span>
              <el-button
                v-if="form.questions.length > 0"
                type="text"
                size="small"
                @click="autoDistributeScore"
                style="margin-left: 10px"
              >
                自动均分总分
              </el-button>
              <el-alert
                v-if="totalAssignedScore > form.totalScore"
                type="error"
                :closable="false"
                style="margin-top: 10px"
              >
                题目分数总和（{{ totalAssignedScore }}分）不能超过试卷总分（{{ form.totalScore }}分）
              </el-alert>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSubmit"
          :disabled="totalAssignedScore > form.totalScore"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 题目选择器 -->
    <QuestionSelector
      v-model="showQuestionSelector"
      :selected-question-ids="form.questions.map(q => q.questionId)"
      :total-score="form.totalScore"
      :existing-questions="form.questions"
      @confirm="handleQuestionsSelected"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPapers, createPaper, updatePaper, deletePaper, getPaper } from '@/api/admin'
import QuestionSelector from '@/components/admin/QuestionSelector.vue'

const papers = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('创建试卷')
const showQuestionSelector = ref(false)
const form = ref({
  id: null,
  title: '',
  description: '',
  totalScore: 100,
  passScore: 60,
  duration: 30,
  questionCount: 0,
  status: 0,
  questions: [] // [{questionId, score, sort}]
})

const fetchPapers = async () => {
  loading.value = true
  try {
    const response = await getPapers()
    papers.value = response.data
  } catch (error) {
    ElMessage.error('获取试卷列表失败')
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  form.value = {
    id: null,
    title: '',
    description: '',
    totalScore: 100,
    passScore: 60,
    duration: 30,
    questionCount: 0,
    status: 0,
    questions: []
  }
  dialogTitle.value = '创建试卷'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  // 先加载试卷详情（包含题目关联）
  try {
    const response = await getPaper(row.id)
    const paperData = response.data
    
    // 初始化表单数据
    form.value = {
      id: paperData.id,
      title: paperData.title || '',
      description: paperData.description || '',
      totalScore: paperData.totalScore || 100,
      passScore: paperData.passScore || 60,
      duration: paperData.duration || 30,
      questionCount: paperData.questionCount || 0,
      status: paperData.status !== undefined ? paperData.status : 0,
      questions: [] // 先初始化为空，下面会填充
    }
    
    // 加载试卷的题目关联
    if (paperData && paperData.questions && paperData.questions.length > 0) {
      // 将后端返回的题目数据转换为前端需要的格式
      form.value.questions = paperData.questions.map(q => ({
        questionId: q.questionId,
        questionContent: q.content || q.questionContent || '题目内容加载中...',
        score: q.score || Math.round(form.value.totalScore / paperData.questions.length),
        sort: q.sort !== undefined ? q.sort : 0
      }))
      
      // 确保题目数量正确
      form.value.questionCount = form.value.questions.length
    }
  } catch (error) {
    console.error('加载试卷详情失败:', error)
    ElMessage.error('加载试卷详情失败')
    // 如果加载失败，至少显示基本信息
    form.value = {
      id: row.id,
      title: row.title || '',
      description: row.description || '',
      totalScore: row.totalScore || 100,
      passScore: row.passScore || 60,
      duration: row.duration || 30,
      questionCount: row.questionCount || 0,
      status: row.status !== undefined ? row.status : 0,
      questions: []
    }
  }
  
  dialogTitle.value = '编辑试卷'
  dialogVisible.value = true
}

const handleQuestionsSelected = (selectedData) => {
  // selectedData 是包含题目和分数的数组 [{question, score}, ...]
  form.value.questions = selectedData.map((item, index) => ({
    questionId: item.question.id,
    questionContent: item.question.content,
    score: item.score || Math.round(form.value.totalScore / selectedData.length),
    sort: index
  }))
  
  form.value.questionCount = selectedData.length
  
  ElMessage.success(`已选择 ${selectedData.length} 道题目`)
}

// 计算已分配的总分数
const totalAssignedScore = computed(() => {
  return form.value.questions.reduce((sum, q) => sum + (q.score || 0), 0)
})

// 更新总分数时验证
const updateTotalScore = () => {
  // 如果总分配分数超过总分，提示用户
  if (totalAssignedScore.value > form.value.totalScore) {
    ElMessage.warning('题目分数总和不能超过试卷总分')
  }
}

// 自动均分总分
const autoDistributeScore = () => {
  if (form.value.questions.length === 0) {
    ElMessage.warning('请先选择题目')
    return
  }
  
  // 直接平均分配总分，而不是加在现有分数上
  const scorePerQuestion = Math.floor(form.value.totalScore / form.value.questions.length)
  const remainder = form.value.totalScore % form.value.questions.length
  
  form.value.questions.forEach((q, index) => {
    q.score = scorePerQuestion + (index < remainder ? 1 : 0)
  })
  
  ElMessage.success('已自动均分总分')
}

const removeQuestionFromPaper = (index) => {
  form.value.questions.splice(index, 1)
  form.value.questionCount = form.value.questions.length
  // 不自动重新分配分数，保持用户设置的分数
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此试卷吗？', '警告', {
      type: 'warning'
    })
    await deletePaper(row.id)
    ElMessage.success('删除成功')
    fetchPapers()
  } catch {
    // 用户取消
  }
}

const handleSubmit = async () => {
  // 验证题目分数总和不能超过试卷总分
  if (form.value.questions && form.value.questions.length > 0) {
    const totalScore = form.value.questions.reduce((sum, q) => sum + (q.score || 0), 0)
    if (totalScore > form.value.totalScore) {
      ElMessage.error(`题目分数总和（${totalScore}分）不能超过试卷总分（${form.value.totalScore}分）`)
      return
    }
  }
  
  try {
    // 准备提交数据，移除不需要的字段
    const submitData = {
      title: form.value.title,
      description: form.value.description,
      totalScore: form.value.totalScore,
      passScore: form.value.passScore,
      duration: form.value.duration,
      questionCount: form.value.questionCount || 0,
      status: form.value.status,
      questions: form.value.questions || []
    }
    
    if (form.value.id) {
      await updatePaper(form.value.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await createPaper(submitData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchPapers()
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '操作失败'
    ElMessage.error(errorMsg)
    console.error('操作失败:', error)
  }
}

onMounted(() => {
  fetchPapers()
})
</script>

<style scoped>
.paper-management {
  background: white;
  padding: 20px;
  border-radius: 4px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>

