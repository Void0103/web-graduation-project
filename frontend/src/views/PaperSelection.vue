<template>
  <div class="paper-selection">
    <el-page-header @back="$router.push('/')">
      <template #content>
        <span class="text-large font-600">选择试卷</span>
      </template>
    </el-page-header>
    
    <div class="papers-container" v-loading="loading">
      <el-empty v-if="!loading && papers.length === 0" description="暂无可用试卷" />
      
      <div v-else class="papers-grid">
        <el-card
          v-for="paper in papers"
          :key="paper.id"
          class="paper-card"
          shadow="hover"
        >
          <template #header>
            <div class="card-header">
              <h3>{{ paper.title }}</h3>
              <el-tag type="success" size="small">已发布</el-tag>
            </div>
          </template>
          
          <div class="paper-info">
            <div class="info-item">
              <el-icon><Document /></el-icon>
              <span>{{ paper.description || '暂无描述' }}</span>
            </div>
            <div class="info-item">
              <el-icon><QuestionFilled /></el-icon>
              <span>题目数量：{{ paper.questionCount }} 题</span>
            </div>
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <span>考试时长：{{ paper.duration }} 分钟</span>
            </div>
            <div class="info-item">
              <el-icon><Trophy /></el-icon>
              <span>总分：{{ paper.totalScore }} 分</span>
            </div>
            <div class="info-item">
              <el-icon><CircleCheck /></el-icon>
              <span>及格分：{{ paper.passScore }} 分</span>
            </div>
          </div>
          
          <template #footer>
            <el-button 
              type="primary" 
              size="large" 
              @click="selectPaper(paper)"
              style="width: 100%"
            >
              开始考试
            </el-button>
          </template>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, QuestionFilled, Clock, Trophy, CircleCheck } from '@element-plus/icons-vue'
import { getPublishedPapers } from '@/api/paper'

const router = useRouter()
const loading = ref(false)
const papers = ref([])

const fetchPapers = async () => {
  loading.value = true
  try {
    const response = await getPublishedPapers()
    papers.value = response.data || []
  } catch (error) {
    ElMessage.error('获取试卷列表失败')
    console.error('获取试卷列表失败:', error)
  } finally {
    loading.value = false
  }
}

const selectPaper = (paper) => {
  router.push(`/exam/paper/${paper.id}`)
}

onMounted(() => {
  fetchPapers()
})
</script>

<style scoped>
.paper-selection {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.papers-container {
  margin-top: 20px;
}

.papers-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.paper-card {
  transition: transform 0.2s;
}

.paper-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.paper-info {
  padding: 10px 0;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  color: #666;
}

.info-item .el-icon {
  margin-right: 8px;
  color: #52c41a;
  font-size: 18px;
}

.info-item:last-child {
  margin-bottom: 0;
}
</style>

