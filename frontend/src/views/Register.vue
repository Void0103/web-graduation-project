<template>
  <div class="register-container">
    <!-- 科技感网格背景 -->
    <div class="grid-background"></div>
    
    <!-- 动态光效线条 -->
    <div class="light-lines">
      <div class="light-line line-1"></div>
      <div class="light-line line-2"></div>
      <div class="light-line line-3"></div>
    </div>
    
    <!-- 背景动画粒子 -->
    <div class="particles">
      <div v-for="i in 50" :key="i" class="particle" :style="getParticleStyle(i)"></div>
    </div>
    
    <!-- 科技感光点 -->
    <div class="tech-dots">
      <div v-for="i in 20" :key="i" class="tech-dot" :style="getTechDotStyle(i)"></div>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="register-wrapper">
      <div class="register-box" :class="{ 'shake': shake }">
        <!-- Logo和标题区域 -->
        <div class="header-section">
          <div class="logo-container">
            <div class="logo-icon">
              <el-icon :size="48"><UserFilled /></el-icon>
            </div>
            <h1 class="main-title">用户注册</h1>
            <p class="subtitle">创建新账号，开始您的学习之旅</p>
          </div>
        </div>
        
        <!-- 表单区域 -->
        <el-form 
          :model="form" 
          :rules="rules" 
          ref="formRef" 
          class="register-form"
          @submit.prevent="handleRegister"
        >
          <transition-group name="fade-up" tag="div">
            <el-form-item prop="username" key="username" class="form-item-animated">
              <div class="input-wrapper">
                <el-icon class="input-icon"><User /></el-icon>
                <el-input
                  v-model="form.username"
                  placeholder="请输入用户名"
                  size="large"
                  class="custom-input"
                  @focus="onInputFocus"
                  @blur="onInputBlur"
                />
              </div>
            </el-form-item>
            
            <el-form-item prop="password" key="password" class="form-item-animated">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Lock /></el-icon>
                <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="请输入密码（至少6位）"
                  size="large"
                  class="custom-input"
                  show-password
                  @focus="onInputFocus"
                  @blur="onInputBlur"
                />
              </div>
            </el-form-item>
            
            <el-form-item prop="realName" key="realName" class="form-item-animated">
              <div class="input-wrapper">
                <el-icon class="input-icon"><UserFilled /></el-icon>
                <el-input
                  v-model="form.realName"
                  placeholder="请输入真实姓名"
                  size="large"
                  class="custom-input"
                  @focus="onInputFocus"
                  @blur="onInputBlur"
                />
              </div>
            </el-form-item>
            
            <el-form-item prop="email" key="email" class="form-item-animated">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Message /></el-icon>
                <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱"
                  size="large"
                  class="custom-input"
                  @focus="onInputFocus"
                  @blur="onInputBlur"
                />
              </div>
            </el-form-item>
            
            <el-form-item prop="phone" key="phone" class="form-item-animated">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Phone /></el-icon>
                <el-input
                  v-model="form.phone"
                  placeholder="请输入手机号（可选）"
                  size="large"
                  class="custom-input"
                  @focus="onInputFocus"
                  @blur="onInputBlur"
                />
              </div>
            </el-form-item>
          </transition-group>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleRegister"
              class="register-button"
            >
              <span v-if="!loading">注册</span>
              <span v-else>注册中...</span>
            </el-button>
          </el-form-item>
          
          <div class="login-link">
            <span>已有账号？</span>
            <el-link 
              type="primary" 
              @click="$router.push('/login')"
              class="link-animated"
            >
              立即登录
            </el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Message, Phone } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const shake = ref(false)

const form = reactive({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 粒子动画样式
const getParticleStyle = (index) => {
  const size = Math.random() * 4 + 2
  const duration = Math.random() * 20 + 10
  const delay = Math.random() * 5
  const left = Math.random() * 100
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${left}%`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`
  }
}

// 科技感光点样式
const getTechDotStyle = (index) => {
  const left = Math.random() * 100
  const top = Math.random() * 100
  const delay = Math.random() * 3
  const duration = 2 + Math.random() * 2
  return {
    left: `${left}%`,
    top: `${top}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}

// 输入框焦点动画
const onInputFocus = (e) => {
  const wrapper = e.target.closest('.input-wrapper')
  if (wrapper) {
    wrapper.classList.add('focused')
  }
}

const onInputBlur = (e) => {
  const wrapper = e.target.closest('.input-wrapper')
  if (wrapper) {
    wrapper.classList.remove('focused')
  }
}

// 注册处理
const handleRegister = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.registerAction(form)
        ElMessage.success({
          message: '注册成功',
          type: 'success',
          duration: 2000
        })
        setTimeout(() => {
          router.push('/')
        }, 500)
      } catch (error) {
        shake.value = true
        setTimeout(() => {
          shake.value = false
        }, 500)
        ElMessage.error(error.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  // 添加页面进入动画
  document.querySelector('.register-box')?.classList.add('animate-in')
})
</script>

<style scoped>
.register-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #0a0e27;
  background-image: 
    linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 50%, rgba(79, 172, 254, 0.1) 100%),
    radial-gradient(circle at 20% 50%, rgba(102, 126, 234, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.3) 0%, transparent 50%);
  background-size: 400% 400%, 100% 100%, 100% 100%;
  animation: gradientShift 15s ease infinite;
  overflow: hidden;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%, 0% 0%, 0% 0%; }
  50% { background-position: 100% 50%, 50% 50%, 50% 50%; }
  100% { background-position: 0% 50%, 0% 0%, 0% 0%; }
}

/* 科技感网格背景 */
.grid-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(102, 126, 234, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(102, 126, 234, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  opacity: 0.3;
  animation: gridMove 20s linear infinite;
  z-index: 1;
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

/* 动态光效线条 */
.light-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  overflow: hidden;
}

.light-line {
  position: absolute;
  width: 2px;
  height: 100%;
  background: linear-gradient(
    to bottom,
    transparent,
    rgba(102, 126, 234, 0.5),
    rgba(79, 172, 254, 0.8),
    rgba(102, 126, 234, 0.5),
    transparent
  );
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.6);
  animation: lightMove 8s ease-in-out infinite;
}

.line-1 {
  left: 20%;
  animation-delay: 0s;
}

.line-2 {
  left: 50%;
  animation-delay: 2s;
  background: linear-gradient(
    to bottom,
    transparent,
    rgba(118, 75, 162, 0.5),
    rgba(240, 147, 251, 0.8),
    rgba(118, 75, 162, 0.5),
    transparent
  );
  box-shadow: 0 0 20px rgba(118, 75, 162, 0.6);
}

.line-3 {
  left: 80%;
  animation-delay: 4s;
}

@keyframes lightMove {
  0%, 100% {
    opacity: 0.3;
    transform: translateY(-100%);
  }
  50% {
    opacity: 1;
    transform: translateY(100%);
  }
}

/* 科技感光点 */
.tech-dots {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.tech-dot {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(102, 126, 234, 0.8);
  border-radius: 50%;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.8), 0 0 20px rgba(102, 126, 234, 0.6);
  animation: techDotPulse 3s ease-in-out infinite;
}

@keyframes techDotPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.5);
  }
}

/* 粒子动画 */
.particles {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 1;
}

.particle {
  position: absolute;
  background: rgba(102, 126, 234, 0.8);
  border-radius: 50%;
  animation: float linear infinite;
  pointer-events: none;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.6);
}

@keyframes float {
  0% {
    transform: translateY(100vh) translateX(0) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) translateX(100px) rotate(360deg);
    opacity: 0;
  }
}

.register-wrapper {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 500px;
  padding: 20px;
}

.register-box {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transform: translateY(0);
  transition: all 0.3s ease;
  animation: slideInUp 0.6s ease-out;
}

.register-box.animate-in {
  animation: slideInUp 0.6s ease-out;
}

.register-box.shake {
  animation: shake 0.5s ease-in-out;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-10px); }
  20%, 40%, 60%, 80% { transform: translateX(10px); }
}

.header-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-container {
  animation: fadeInDown 0.8s ease-out;
}

.logo-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  margin-bottom: 20px;
  color: white;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 15px 40px rgba(102, 126, 234, 0.6);
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.main-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  font-size: 14px;
  color: #8c8c8c;
  margin: 0;
}

.register-form {
  margin-top: 32px;
}

.form-item-animated {
  margin-bottom: 20px;
  width: 100%;
}

:deep(.form-item-animated .el-form-item__content) {
  width: 100%;
}

.fade-up-enter-active,
.fade-up-leave-active {
  transition: all 0.4s ease;
}

.fade-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.fade-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  transition: all 0.3s ease;
}

.input-wrapper.focused {
  transform: translateY(-2px);
}

.input-icon {
  position: absolute;
  left: 16px;
  z-index: 10;
  color: #8c8c8c;
  font-size: 20px;
  transition: all 0.3s ease;
}

.input-wrapper.focused .input-icon {
  color: #667eea;
  transform: scale(1.1);
}

:deep(.custom-input) {
  width: 100%;
  transition: all 0.3s ease;
}

:deep(.custom-input .el-input__wrapper) {
  width: 100%;
  padding-left: 48px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

:deep(.custom-input .el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

:deep(.custom-input.is-focus .el-input__wrapper) {
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
  border-color: #667eea;
}

.register-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  margin-top: 8px;
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.register-button:active {
  transform: translateY(0);
}

.login-link {
  text-align: center;
  margin-top: 24px;
  color: #8c8c8c;
  font-size: 14px;
}

.link-animated {
  font-weight: 600;
  transition: all 0.3s ease;
}

.link-animated:hover {
  transform: translateX(4px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-box {
    padding: 32px 24px;
    border-radius: 20px;
  }
  
  .main-title {
    font-size: 24px;
  }
  
  .logo-icon {
    width: 64px;
    height: 64px;
  }
  
  .form-item-animated {
    margin-bottom: 16px;
  }
}
</style>