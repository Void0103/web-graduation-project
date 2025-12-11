<template>
  <div class="dashboard">
    <h2>数据概览</h2>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalExams || 0 }}</div>
              <div class="stat-label">总考试次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.completedExams || 0 }}</div>
              <div class="stat-label">已完成考试</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.averageScore || 0 }}</div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #F56C6C;">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.passRate || 0 }}%</div>
              <div class="stat-label">及格率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 更多统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #909399;">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.inProgressExams || 0 }}</div>
              <div class="stat-label">进行中考试</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon><QuestionFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalQuestions || 0 }}</div>
              <div class="stat-label">总题目数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ userStats.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ paperStats.totalPapers || 0 }}</div>
              <div class="stat-label">总试卷数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 每日考试趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>每日考试趋势（最近30天）</span>
            </div>
          </template>
          <div ref="dailyChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
      
      <!-- 分数分布图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>分数分布统计</span>
            </div>
          </template>
          <div ref="scoreChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 试卷统计表格 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>试卷统计详情</span>
            </div>
          </template>
          <el-table :data="paperStatsList" style="width: 100%" v-loading="loading">
            <el-table-column prop="paperTitle" label="试卷名称" />
            <el-table-column prop="totalExams" label="总考试次数" width="120" />
            <el-table-column prop="completedExams" label="已完成次数" width="120" />
            <el-table-column prop="averageScore" label="平均分" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.averageScore >= 60 ? '#67C23A' : '#F56C6C' }">
                  {{ row.averageScore }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="maxScore" label="最高分" width="100" />
            <el-table-column prop="passRate" label="及格率" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.passRate >= 60 ? '#67C23A' : '#F56C6C' }">
                  {{ row.passRate }}%
                </span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 用户统计表格 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户统计详情</span>
            </div>
          </template>
          <el-table :data="userStatsList" style="width: 100%" v-loading="loading" max-height="400">
            <el-table-column prop="username" label="用户名" width="150" />
            <el-table-column prop="totalExams" label="总考试次数" width="120" />
            <el-table-column prop="completedExams" label="已完成次数" width="120" />
            <el-table-column prop="averageScore" label="平均分" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.averageScore >= 60 ? '#67C23A' : '#F56C6C' }">
                  {{ row.averageScore }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="maxScore" label="最高分" width="100" />
            <el-table-column prop="passedCount" label="及格次数" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { 
  Document, CircleCheck, Star, Trophy, Clock, 
  QuestionFilled, User 
} from '@element-plus/icons-vue'
import { 
  getOverallStatistics, 
  getDailyStatistics, 
  getScoreDistribution,
  getPaperStatisticsList,
  getUserStatisticsList
} from '@/api/admin'

const stats = ref({})
const userStats = ref({ totalUsers: 0 })
const paperStats = ref({ totalPapers: 0 })
const paperStatsList = ref([])
const userStatsList = ref([])
const loading = ref(false)

const dailyChartRef = ref(null)
const scoreChartRef = ref(null)
let dailyChart = null
let scoreChart = null

// 加载总体统计
const loadOverallStats = async () => {
  try {
    const response = await getOverallStatistics()
    stats.value = response.data
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 加载每日统计图表
const loadDailyChart = async () => {
  try {
    const response = await getDailyStatistics()
    const data = response.data
    
    if (!dailyChartRef.value) return
    
    if (!dailyChart) {
      dailyChart = echarts.init(dailyChartRef.value)
    }
    
    const option = {
      title: {
        text: '每日考试趋势',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross'
        }
      },
      legend: {
        data: ['总考试数', '已完成数'],
        bottom: 10
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data.dates || [],
        axisLabel: {
          rotate: 45,
          fontSize: 10
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '总考试数',
          type: 'line',
          data: data.totalCounts || [],
          smooth: true,
          itemStyle: {
            color: '#409EFF'
          },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
              ]
            }
          }
        },
        {
          name: '已完成数',
          type: 'line',
          data: data.completedCounts || [],
          smooth: true,
          itemStyle: {
            color: '#67C23A'
          },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
              ]
            }
          }
        }
      ]
    }
    
    dailyChart.setOption(option)
    
    // 响应式调整
    window.addEventListener('resize', () => {
      dailyChart?.resize()
    })
  } catch (error) {
    console.error('加载每日统计失败:', error)
  }
}

// 加载分数分布图表
const loadScoreChart = async () => {
  try {
    const response = await getScoreDistribution()
    const data = response.data
    
    if (!scoreChartRef.value) return
    
    if (!scoreChart) {
      scoreChart = echarts.init(scoreChartRef.value)
    }
    
    const option = {
      title: {
        text: '分数分布',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        bottom: 10
      },
      series: [
        {
          name: '分数分布',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: true,
            formatter: '{b}\n{d}%'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 14,
              fontWeight: 'bold'
            }
          },
          data: (data.labels || []).map((label, index) => ({
            value: data.values[index] || 0,
            name: label
          }))
        }
      ]
    }
    
    scoreChart.setOption(option)
    
    // 响应式调整
    window.addEventListener('resize', () => {
      scoreChart?.resize()
    })
  } catch (error) {
    console.error('加载分数分布失败:', error)
  }
}

// 加载试卷统计列表
const loadPaperStats = async () => {
  loading.value = true
  try {
    const response = await getPaperStatisticsList()
    paperStatsList.value = response.data || []
    paperStats.value.totalPapers = paperStatsList.value.length
  } catch (error) {
    console.error('加载试卷统计失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载用户统计列表
const loadUserStats = async () => {
  loading.value = true
  try {
    const response = await getUserStatisticsList()
    userStatsList.value = response.data || []
    userStats.value.totalUsers = userStatsList.value.length
  } catch (error) {
    console.error('加载用户统计失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadOverallStats()
  await loadPaperStats()
  await loadUserStats()
  
  // 等待DOM渲染完成后再初始化图表
  await nextTick()
  await loadDailyChart()
  await loadScoreChart()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background: #f5f5f5;
  min-height: calc(100vh - 60px);
}

.dashboard h2 {
  margin-bottom: 20px;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.charts-row {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  color: #303133;
}

:deep(.el-card__body) {
  padding: 20px;
}

:deep(.el-table) {
  font-size: 14px;
}
</style>
