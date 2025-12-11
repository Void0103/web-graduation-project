<template>
  <div class="question-management">
    <div class="header">
      <h2>题库管理</h2>
      <div class="header-actions">
        <el-select 
          v-model="filterType" 
          placeholder="筛选题型" 
          style="width: 150px; margin-right: 10px;"
          clearable
          @change="handleFilterChange"
        >
          <el-option label="全部" value="" />
          <el-option label="单选题" value="SINGLE_CHOICE" />
          <el-option label="多选题" value="MULTIPLE_CHOICE" />
          <el-option label="判断题" value="JUDGMENT" />
        </el-select>
        <el-button type="primary" @click="handleCreate">添加题目</el-button>
      </div>
    </div>
    
    <el-table :data="filteredQuestions" style="width: 100%" v-loading="loading" :default-sort="{ prop: 'id', order: 'ascending' }">
      <el-table-column prop="id" label="ID" width="80" sortable />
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
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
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
    
    <!-- 题目编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="题目内容">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="题型">
          <el-radio-group v-model="form.type">
            <el-radio label="SINGLE_CHOICE">单选题</el-radio>
            <el-radio label="MULTIPLE_CHOICE">多选题</el-radio>
            <el-radio label="JUDGMENT">判断题</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 'SINGLE_CHOICE' || form.type === 'MULTIPLE_CHOICE'" label="选项">
          <div v-for="(option, key) in form.options" :key="key" class="option-row">
            <el-input v-model="form.options[key]" :placeholder="key" style="width: 90%" />
            <el-button @click="deleteOption(key)">删除</el-button>
          </div>
          <el-button @click="addOption">添加选项</el-button>
        </el-form-item>
        <el-form-item v-if="form.type === 'JUDGMENT'" label="正确答案">
          <el-radio-group v-model="form.answer">
            <el-radio label="正确">正确</el-radio>
            <el-radio label="错误">错误</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-else label="正确答案">
          <el-input v-model="form.answer" :placeholder="form.type === 'MULTIPLE_CHOICE' ? '多个答案用逗号分隔，如：A,B,C' : '请输入答案，如：A'" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" />
        </el-form-item>
        <el-form-item label="难度">
          <el-rate v-model="form.difficulty" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model.number="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getQuestions, createQuestion, updateQuestion, deleteQuestion } from '@/api/admin'

const questions = ref([])
const filteredQuestions = ref([])
const filterType = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('添加题目')
const form = ref({
  id: null,
  content: '',
  type: 'SINGLE_CHOICE',
  options: { A: '', B: '', C: '', D: '' },
  answer: '',
  analysis: '',
  difficulty: 1,
  status: 1
})

const fetchQuestions = async () => {
  loading.value = true
  try {
    const response = await getQuestions()
    const data = response.data || []
    
    // 调试：打印接收到的数据
    console.log('获取到的题目数据:', data)
    data.forEach((q, index) => {
      console.log(`题目${index + 1}: ID=${q.id}, Status=${q.status}, Type=${typeof q.status}`)
    })
    
    // 确保status是数字类型，正确映射数据库值（包括0值）
    questions.value = data.map(q => {
      let statusValue = 1 // 默认值
      
      // 明确检查status是否存在（包括0值）
      // 使用严格检查，因为0是有效值
      if (q.hasOwnProperty('status') && q.status !== undefined && q.status !== null && q.status !== '') {
        if (typeof q.status === 'string') {
          const parsed = parseInt(q.status, 10)
          if (!isNaN(parsed)) {
            statusValue = parsed
          }
        } else {
          const numStatus = Number(q.status)
          if (!isNaN(numStatus)) {
            statusValue = numStatus
          }
        }
      }
      
      // 确保是0或1
      if (statusValue !== 0 && statusValue !== 1) {
        statusValue = statusValue > 0 ? 1 : 0
      }
      
      console.log(`题目${q.id}: 原始status=${q.status}(${typeof q.status}), 处理后status=${statusValue}`)
      
      return {
        ...q,
        status: statusValue
      }
    })
    
    console.log('处理后的题目数据:', questions.value)
    
    // 应用筛选
    applyFilter()
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '获取题目列表失败'
    ElMessage.error(errorMsg)
    console.error('获取题目列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  applyFilter()
}

const applyFilter = () => {
  if (!filterType.value) {
    // 显示全部，按ID排序
    filteredQuestions.value = [...questions.value].sort((a, b) => a.id - b.id)
  } else {
    // 按题型筛选，并按ID排序
    filteredQuestions.value = questions.value
      .filter(q => q.type === filterType.value)
      .sort((a, b) => a.id - b.id)
  }
}

const handleCreate = () => {
  form.value = {
    id: null,
    content: '',
    type: 'SINGLE_CHOICE',
    options: { A: '', B: '', C: '', D: '' },
    answer: '',
    analysis: '',
    difficulty: 1,
    status: 1
  }
  dialogTitle.value = '添加题目'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  // 处理options：如果是字符串则解析，如果是对象则直接使用
  let options = { A: '', B: '', C: '', D: '' }
  if (row.options) {
    if (typeof row.options === 'string') {
      try {
        options = JSON.parse(row.options)
      } catch (e) {
        console.error('解析options失败:', e)
      }
    } else if (typeof row.options === 'object') {
      options = { ...row.options }
    }
  }
  
  // 处理status：正确读取数据库中的值，包括0值
  // 使用 hasOwnProperty 确保status字段存在，即使值是0
  let status = 1 // 默认值
  
  // 检查status字段是否存在（0是有效值，不能当作不存在）
  if (row.hasOwnProperty('status')) {
    if (row.status === 0) {
      // 明确处理0值
      status = 0
    } else if (row.status === 1) {
      status = 1
    } else if (row.status !== undefined && row.status !== null && row.status !== '') {
      // 处理其他情况
      if (typeof row.status === 'string') {
        const parsed = parseInt(row.status, 10)
        if (!isNaN(parsed)) {
          status = parsed === 0 ? 0 : (parsed === 1 ? 1 : 1)
        }
      } else {
        const numStatus = Number(row.status)
        if (!isNaN(numStatus)) {
          status = numStatus === 0 ? 0 : (numStatus === 1 ? 1 : 1)
        }
      }
    }
  }
  
  // 确保status是0或1
  if (status !== 0 && status !== 1) {
    status = 1
  }
  
  console.log('=== 编辑题目状态处理 ===')
  console.log('原始row对象:', row)
  console.log('row.hasOwnProperty("status"):', row.hasOwnProperty('status'))
  console.log('row.status值:', row.status, '类型:', typeof row.status)
  console.log('row.status === 0:', row.status === 0)
  console.log('row.status === 1:', row.status === 1)
  console.log('处理后的status:', status, '类型:', typeof status)
  console.log('======================')
  
  form.value = {
    id: row.id,
    content: row.content || '',
    type: row.type || 'SINGLE_CHOICE',
    options: options,
    answer: row.answer || '',
    analysis: row.analysis || '',
    difficulty: row.difficulty || 1,
    status: status, // 确保是数字类型 0 或 1
    sort: row.sort || 0
  }
  console.log('编辑题目 - 原始数据:', row)
  console.log('编辑题目 - 原始status:', row.status, '类型:', typeof row.status)
  console.log('编辑题目 - 处理后的status:', status, '类型:', typeof status)
  console.log('编辑题目 - 表单数据:', form.value)
  dialogTitle.value = '编辑题目'
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此题目吗？', '警告', {
      type: 'warning'
    })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    await fetchQuestions()
  } catch {
    // 用户取消
  }
}

const getStatusType = (status) => {
  if (status === null || status === undefined) return 'info'
  const statusNum = typeof status === 'string' ? parseInt(status) : Number(status)
  return (statusNum === 1 || statusNum === '1') ? 'success' : 'info'
}

const getStatusText = (status) => {
  if (status === null || status === undefined) return '禁用'
  const statusNum = typeof status === 'string' ? parseInt(status) : Number(status)
  return (statusNum === 1 || statusNum === '1') ? '启用' : '禁用'
}

const getTypeText = (type) => {
  if (type === 'SINGLE_CHOICE') return '单选题'
  if (type === 'MULTIPLE_CHOICE') return '多选题'
  if (type === 'JUDGMENT') return '判断题'
  return type || '未知'
}

const getTypeTagType = (type) => {
  if (type === 'SINGLE_CHOICE') return 'primary'
  if (type === 'MULTIPLE_CHOICE') return 'success'
  if (type === 'JUDGMENT') return 'warning'
  return 'info'
}

const addOption = () => {
  const keys = Object.keys(form.value.options)
  const nextKey = String.fromCharCode(keys[keys.length - 1].charCodeAt(0) + 1)
  form.value.options[nextKey] = ''
}

const deleteOption = (key) => {
  delete form.value.options[key]
}

const handleSubmit = async () => {
  try {
    // 验证必填字段
    if (!form.value.content || !form.value.answer) {
      ElMessage.warning('请填写题目内容和正确答案')
      return
    }
    
    // 如果是单选题或多选题，验证选项
    if (form.value.type === 'SINGLE_CHOICE' || form.value.type === 'MULTIPLE_CHOICE') {
      const hasOptions = form.value.options && Object.keys(form.value.options).some(key => {
        const value = form.value.options[key]
        return value && value.trim() !== ''
      })
      if (!hasOptions) {
        ElMessage.warning('请至少填写一个选项')
        return
      }
    }
    
    // 确保status是数字类型
    let statusValue = 1
    if (form.value.status !== undefined && form.value.status !== null) {
      if (typeof form.value.status === 'string') {
        statusValue = parseInt(form.value.status)
      } else if (typeof form.value.status === 'number') {
        statusValue = form.value.status
      } else {
        statusValue = form.value.status ? 1 : 0
      }
    }
    
    console.log('提交数据 - Status值:', statusValue, '类型:', typeof statusValue)
    console.log('提交数据 - 表单Status:', form.value.status, '类型:', typeof form.value.status)
    
    // 准备提交数据
    const data = {
      content: form.value.content,
      type: form.value.type,
      options: (form.value.type === 'SINGLE_CHOICE' || form.value.type === 'MULTIPLE_CHOICE') ? form.value.options : null,
      answer: form.value.answer,
      analysis: form.value.analysis || '',
      difficulty: form.value.difficulty || 1,
      status: statusValue, // 确保是数字
      sort: form.value.sort || 0
    }
    
    console.log('提交的完整数据:', JSON.stringify(data, null, 2))
    
    if (form.value.id) {
      const response = await updateQuestion(form.value.id, data)
      console.log('更新响应:', response)
      ElMessage.success('更新成功')
    } else {
      await createQuestion(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await fetchQuestions()
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '操作失败'
    ElMessage.error(errorMsg)
    console.error('操作失败:', error)
    console.error('错误详情:', error.response?.data)
  }
}

onMounted(() => {
  fetchQuestions()
})
</script>

<style scoped>
.question-management {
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

.header-actions {
  display: flex;
  align-items: center;
}

.option-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  gap: 10px;
}
</style>

