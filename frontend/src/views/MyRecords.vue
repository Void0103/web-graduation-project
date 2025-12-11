<template>
  <div class="my-records">
    <el-page-header @back="$router.push('/')">
      <template #content>
        <span class="text-large font-600">我的考试记录</span>
      </template>
    </el-page-header>
    
    <el-tabs v-model="activeTab" class="records-tabs">
      <el-tab-pane label="全部记录" name="all">
        <el-table :data="allRecords" style="width: 100%" v-loading="loading">
          <el-table-column prop="paperTitle" label="试卷名称" />
          <el-table-column prop="startTime" label="开始时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180">
            <template #default="{ row }">
              {{ row.submitTime ? formatTime(row.submitTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                {{ row.status === 1 ? '已完成' : '进行中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="得分" width="120">
            <template #default="{ row }">
              <span v-if="row.totalScore !== null" :class="getScoreClass(row)">
                {{ row.totalScore }}分
                <el-tag v-if="row.passed !== null" :type="row.passed ? 'success' : 'danger'" size="small" style="margin-left: 5px">
                  {{ row.passed ? '及格' : '不及格' }}
                </el-tag>
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button 
                v-if="row.status === 1" 
                size="small" 
                @click="viewDetail(row.id)"
              >
                查看详情
              </el-button>
              <el-button 
                v-else 
                size="small" 
                type="primary"
                @click="continueExam(row.id)"
              >
                继续考试
              </el-button>
              <el-button 
                size="small" 
                type="danger"
                @click="handleDelete(row.id)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="已完成" name="completed">
        <el-table :data="completedRecords" style="width: 100%" v-loading="loading">
          <el-table-column prop="paperTitle" label="试卷名称" />
          <el-table-column prop="startTime" label="开始时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="submitTime" label="提交时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.submitTime) }}
            </template>
          </el-table-column>
          <el-table-column label="得分" width="120">
            <template #default="{ row }">
              <span :class="getScoreClass(row)">
                {{ row.totalScore }}分
                <el-tag :type="row.passed ? 'success' : 'danger'" size="small" style="margin-left: 5px">
                  {{ row.passed ? '及格' : '不及格' }}
                </el-tag>
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" @click="viewDetail(row.id)">查看详情</el-button>
              <el-button 
                size="small" 
                type="danger"
                @click="handleDelete(row.id)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyRecords, getMyCompletedRecords, deleteRecord } from '@/api/record'

const router = useRouter()
const loading = ref(false)
const activeTab = ref('all')
const allRecords = ref([])
const completedRecords = ref([])

const fetchRecords = async () => {
  loading.value = true
  try {
    const [allRes, completedRes] = await Promise.all([
      getMyRecords(),
      getMyCompletedRecords()
    ])
    allRecords.value = allRes.data || []
    completedRecords.value = completedRes.data || []
  } catch (error) {
    console.error('获取考试记录失败:', error)
  } finally {
    loading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const getScoreClass = (row) => {
  if (row.totalScore === null) return ''
  if (row.passed) return 'score-passed'
  return 'score-failed'
}

const viewDetail = (recordId) => {
  router.push(`/exam/result/${recordId}`)
}

const continueExam = (recordId) => {
  router.push(`/exam/continue/${recordId}`)
}

const handleDelete = async (recordId) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条考试记录吗？删除后将无法恢复。',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteRecord(recordId)
    ElMessage.success('删除成功')
    // 重新获取记录列表
    fetchRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.my-records {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.records-tabs {
  margin-top: 20px;
}

.score-passed {
  color: #52c41a;
  font-weight: bold;
}

.score-failed {
  color: #ff4d4f;
  font-weight: bold;
}
</style>

