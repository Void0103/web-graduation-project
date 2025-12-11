<template>
  <div class="home-container">
    <el-header class="header">
      <div class="header-content">
        <h1 class="logo">垃圾分类考试系统</h1>
        <div class="user-info" v-if="authStore.isAuthenticated">
          <el-button v-if="authStore.userInfo?.role === 'ADMIN'" @click="$router.push('/admin/dashboard')" type="primary">
            管理后台
          </el-button>
          <el-button @click="$router.push('/my-records')">我的成绩</el-button>
          <el-button @click="$router.push('/wrong-questions')">错题本</el-button>
          <span>欢迎，{{ authStore.userInfo?.realName || authStore.userInfo?.username }}</span>
          <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
        </div>
        <div class="login-buttons" v-else>
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </div>
      </div>
    </el-header>
    
    <el-main class="main-content">
      <div class="banner">
        <h2>垃圾分类知识考试</h2>
        <p>测试您对垃圾分类知识的掌握程度</p>
      </div>
      
      <div class="content-section">
        <el-card class="exam-card">
          <template #header>
            <div class="card-header">
              <span>开始考试</span>
            </div>
          </template>
          <div class="exam-info">
            <p>点击下方按钮开始考试</p>
            <el-button 
              type="primary" 
              size="large" 
              @click="handleStartExam"
              :disabled="!authStore.isAuthenticated"
            >
              开始考试
            </el-button>
            <p v-if="!authStore.isAuthenticated" class="tip">请先登录</p>
          </div>
        </el-card>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

const handleStartExam = () => {
  router.push('/papers')
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
}

.header {
  background: #52c41a;
  color: white;
  padding: 0;
  line-height: 60px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  margin: 0;
  font-size: 24px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.banner {
  text-align: center;
  padding: 60px 0;
  background: linear-gradient(135deg, #52c41a 0%, #1890ff 100%);
  border-radius: 8px;
  color: white;
  margin-bottom: 40px;
}

.banner h2 {
  font-size: 36px;
  margin-bottom: 10px;
}

.banner p {
  font-size: 18px;
  opacity: 0.9;
}

.content-section {
  display: flex;
  justify-content: center;
}

.exam-card {
  width: 600px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.exam-info {
  text-align: center;
  padding: 40px 0;
}

.exam-info p {
  margin-bottom: 20px;
  color: #595959;
}

.tip {
  margin-top: 10px;
  color: #ff4d4f;
  font-size: 14px;
}
</style>
