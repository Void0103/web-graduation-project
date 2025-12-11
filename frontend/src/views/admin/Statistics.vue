<template>
  <div class="statistics-container">
    <div class="statistics">
      <h2>数据统计</h2>
      
      <el-tabs v-model="activeTab" class="statistics-tabs">
        <!-- 总体统计 -->
        <el-tab-pane label="总体统计" name="overall">
          <div class="tab-content">
            <!-- 统计指标卡片 -->
            <el-card class="stats-card">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                  <div class="stat-box">
                    <div class="stat-value">{{ overallStats.totalExams || 0 }}</div>
                    <div class="stat-label">总考试次数</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                  <div class="stat-box">
                    <div class="stat-value">{{ overallStats.completedExams || 0 }}</div>
                    <div class="stat-label">已完成考试</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                  <div class="stat-box">
                    <div class="stat-value">{{ overallStats.averageScore || 0 }}</div>
                    <div class="stat-label">平均分</div>
                  </div>
                </el-col>
                <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                  <div class="stat-box">
                    <div class="stat-value">{{ overallStats.passRate || 0 }}%</div>
                    <div class="stat-label">及格率</div>
                  </div>
                </el-col>
              </el-row>
            </el-card>

            <!-- 统计指标对比柱状图 -->
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>核心指标对比</span>
                </div>
              </template>
              <div ref="overallChartRef" class="chart-container"></div>
            </el-card>
          </div>
        </el-tab-pane>
        
        <!-- 试卷统计 -->
        <el-tab-pane label="试卷统计" name="paper">
          <div class="tab-content">
            <el-card class="paper-card">
              <el-select 
                v-model="selectedPaperId" 
                placeholder="选择试卷" 
                class="paper-select"
                @change="handlePaperChange"
              >
                <el-option
                  v-for="paper in papers"
                  :key="paper.id"
                  :label="paper.title"
                  :value="paper.id"
                />
              </el-select>
              
              <div v-if="paperStats" class="paper-stats-content">
                <!-- 统计指标 -->
                <el-row :gutter="20" class="paper-stats-row">
                  <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                    <div class="stat-box">
                      <div class="stat-value">{{ paperStats.totalExams || 0 }}</div>
                      <div class="stat-label">总考试次数</div>
                    </div>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                    <div class="stat-box">
                      <div class="stat-value">{{ paperStats.averageScore || 0 }}</div>
                      <div class="stat-label">平均分</div>
                    </div>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                    <div class="stat-box">
                      <div class="stat-value">{{ paperStats.maxScore || 0 }}</div>
                      <div class="stat-label">最高分</div>
                    </div>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
                    <div class="stat-box">
                      <div class="stat-value">{{ paperStats.passRate || 0 }}%</div>
                      <div class="stat-label">及格率</div>
                    </div>
                  </el-col>
                </el-row>

                <!-- 试卷指标柱状图 -->
                <el-card class="chart-card">
                  <template #header>
                    <div class="card-header">
                      <span>试卷综合评估</span>
                    </div>
                  </template>
                  <div ref="paperChartRef" class="chart-container"></div>
                </el-card>
              </div>
              
              <el-empty v-else description="请选择一个试卷查看统计信息" />
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverallStatistics, getPaperStatistics, getPapers } from '@/api/admin'

const activeTab = ref('overall')
const overallStats = ref({})
const papers = ref([])
const selectedPaperId = ref(null)
const paperStats = ref(null)

const overallChartRef = ref(null)
const paperChartRef = ref(null)
let overallChart = null
let paperChart = null

// 防抖函数
const debounce = (func, wait) => {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// 图表 resize 处理函数
const handleResize = debounce(() => {
  if (overallChart) {
    overallChart.resize()
  }
  if (paperChart) {
    paperChart.resize()
  }
}, 300)

// 加载总体统计
const fetchOverallStats = async () => {
  try {
    const response = await getOverallStatistics()
    overallStats.value = response.data
    await nextTick()
    initOverallChart()
  } catch (error) {
    console.error('获取总体统计失败:', error)
  }
}

// 初始化总体统计柱状图
const initOverallChart = () => {
  if (!overallChartRef.value) return
  
  // 如果图表已存在，先销毁
  if (overallChart) {
    overallChart.dispose()
  }
  
  overallChart = echarts.init(overallChartRef.value)
  
  const stats = overallStats.value
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['总考试次数', '已完成考试', '进行中考试', '平均分', '及格率(%)'],
      axisLabel: {
        rotate: 0,
        fontSize: 12,
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        show: true,
        lineStyle: {
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: '数值',
        type: 'bar',
        data: [
          stats.totalExams || 0,
          stats.completedExams || 0,
          stats.inProgressExams || 0,
          stats.averageScore || 0,
          stats.passRate || 0
        ],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#2378f7' },
              { offset: 0.7, color: '#2378f7' },
              { offset: 1, color: '#83bff6' }
            ])
          }
        },
        label: {
          show: true,
          position: 'top',
          formatter: '{c}'
        }
      }
    ]
  }
  
  overallChart.setOption(option, true)
}

// 加载试卷列表
const fetchPapers = async () => {
  try {
    const response = await getPapers()
    papers.value = response.data
    // 默认选择第一个试卷
    if (papers.value.length > 0 && !selectedPaperId.value) {
      selectedPaperId.value = papers.value[0].id
      await fetchPaperStats(papers.value[0].id)
    }
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  }
}

// 加载试卷统计
const fetchPaperStats = async (paperId) => {
  if (!paperId) return
  try {
    const response = await getPaperStatistics(paperId)
    paperStats.value = response.data
    await nextTick()
    initPaperChart()
  } catch (error) {
    console.error('获取试卷统计失败:', error)
  }
}

// 初始化试卷横向柱状图
const initPaperChart = () => {
  if (!paperChartRef.value || !paperStats.value) return
  
  // 如果图表已存在，先销毁
  if (paperChart) {
    paperChart.dispose()
  }
  
  paperChart = echarts.init(paperChartRef.value)
  
  const stats = paperStats.value
  
  // 确保所有值都是数字类型
  const averageScore = Number(stats.averageScore) || 0
  const maxScore = Number(stats.maxScore) || 0
  const passRate = Number(stats.passRate) || 0
  const totalExams = Number(stats.totalExams) || 0
  const completedExams = Number(stats.completedExams) || 0
  
  // 计算完成率（已完成/总数 * 100）
  const completionRate = totalExams > 0 ? (completedExams / totalExams * 100) : 0
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params) {
        const param = params[0]
        const units = ['分', '分', '%', '%', '次']
        const index = param.dataIndex
        return param.name + '<br/>' + param.seriesName + ': ' + param.value + units[index]
      }
    },
    grid: {
      left: '20%',
      right: '5%',
      bottom: '10%',
      top: '3%',
      containLabel: false
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        fontSize: 12
      },
      splitLine: {
        show: true,
        lineStyle: {
          type: 'dashed'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: ['平均分', '最高分', '及格率', '完成率', '考试次数'],
      axisLabel: {
        fontSize: 13,
        color: '#333',
        margin: 10,
        interval: 0
      }
    },
    series: [
      {
        name: '试卷指标',
        type: 'bar',
        data: [
          {
            value: averageScore,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#83bff6' },
                { offset: 0.5, color: '#188df0' },
                { offset: 1, color: '#188df0' }
              ])
            }
          },
          {
            value: maxScore,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#67C23A' },
                { offset: 0.5, color: '#5daf34' },
                { offset: 1, color: '#5daf34' }
              ])
            }
          },
          {
            value: passRate,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#E6A23C' },
                { offset: 0.5, color: '#cf9236' },
                { offset: 1, color: '#cf9236' }
              ])
            }
          },
          {
            value: completionRate,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#F56C6C' },
                { offset: 0.5, color: '#e85a5a' },
                { offset: 1, color: '#e85a5a' }
              ])
            }
          },
          {
            value: totalExams,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#909399' },
                { offset: 0.5, color: '#7a7d81' },
                { offset: 1, color: '#7a7d81' }
              ])
            }
          }
        ],
        label: {
          show: true,
          position: 'right',
          fontSize: 13,
          fontWeight: 'bold',
          formatter: function(params) {
            const units = ['分', '分', '%', '%', '次']
            return params.value.toFixed(1) + units[params.dataIndex]
          }
        },
        barWidth: '60%',
        barMaxWidth: 40
      }
    ]
  }
  
  paperChart.setOption(option, true)
}

// 处理试卷选择变化
const handlePaperChange = (paperId) => {
  fetchPaperStats(paperId)
}

// 监听标签页切换，重新渲染图表
watch(activeTab, async (newTab) => {
  await nextTick()
  if (newTab === 'overall') {
    initOverallChart()
  } else if (newTab === 'paper' && paperStats.value) {
    initPaperChart()
  }
})

onMounted(async () => {
  await fetchOverallStats()
  await fetchPapers()
  // 添加全局 resize 监听
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  // 清理事件监听
  window.removeEventListener('resize', handleResize)
  // 销毁图表实例
  if (overallChart) {
    overallChart.dispose()
    overallChart = null
  }
  if (paperChart) {
    paperChart.dispose()
    paperChart = null
  }
})
</script>

<style scoped>
.statistics-container {
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.statistics {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  padding: 16px;
  border-radius: 4px;
  overflow: hidden;
}

.statistics h2 {
  margin: 0 0 16px 0;
  font-size: 20px;
  font-weight: 600;
}

.statistics-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

:deep(.el-tabs__content) {
  flex: 1;
  overflow: hidden;
  padding-top: 16px;
}

:deep(.el-tab-pane) {
  height: 100%;
  overflow: hidden;
}

.tab-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.stats-card {
  flex-shrink: 0;
}

.chart-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

:deep(.chart-card .el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow: hidden;
  min-height: 0;
}

.chart-container {
  flex: 1;
  width: 100%;
  min-height: 0;
}

.paper-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

:deep(.paper-card .el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow: hidden;
  min-height: 0;
}

.paper-stats-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  min-height: 0;
}

.paper-stats-row {
  flex-shrink: 0;
}

.stat-box {
  text-align: center;
  padding: 16px;
  border-right: 1px solid #f0f0f0;
}

.stat-box:last-child {
  border-right: none;
}

/* 移动端移除右边框 */
@media (max-width: 768px) {
  .stat-box {
    border-right: none;
    border-bottom: 1px solid #f0f0f0;
  }
  
  .stat-box:last-child {
    border-bottom: none;
  }
}

/* 平板端 */
@media (min-width: 768px) and (max-width: 992px) {
  .stat-box:nth-child(2n) {
    border-right: none;
  }
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.card-header {
  font-weight: 600;
  color: #303133;
}

:deep(.el-card__body) {
  padding: 16px;
}

.paper-select {
  width: 100%;
  margin-bottom: 16px;
  flex-shrink: 0;
}

@media (min-width: 768px) {
  .paper-select {
    width: 300px;
  }
}

/* 图表响应式 */
@media (max-width: 768px) {
  .statistics {
    padding: 12px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .chart-container {
    min-height: 300px;
  }
}
</style>
