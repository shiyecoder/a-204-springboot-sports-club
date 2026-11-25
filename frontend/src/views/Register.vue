<template>
  <div class="register-page">
    <!-- 左侧背景区域 -->
    <div class="register-left">
      <div class="brand-overlay">
        <div class="brand-content">
          <div class="brand-logo">
            <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="24" cy="24" r="22" stroke="white" stroke-width="2"/>
              <path d="M16 32 L24 14 L32 32" stroke="white" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
              <path d="M18.5 27 H29.5" stroke="white" stroke-width="2" stroke-linecap="round"/>
              <circle cx="24" cy="12" r="2" fill="white"/>
            </svg>
          </div>
          <h1 class="brand-name">野草体育俱乐部</h1>
          <div class="brand-divider"></div>
          <p class="brand-slogan">专业体育管理 · 高效运营服务</p>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>场馆预约管理</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>会员运营体系</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>赛事活动组织</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单 -->
    <div class="register-right">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>创建账号</h2>
          <p>注册成为会员，享受更多服务</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" class="register-form" @submit.prevent>
          <el-form-item prop="username">
            <label class="field-label">用户名</label>
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <label class="field-label">密码</label>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <label class="field-label">确认密码</label>
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item prop="nickname">
            <label class="field-label">昵称</label>
            <el-input
              v-model="form.nickname"
              placeholder="请输入昵称"
              size="large"
              prefix-icon="UserFilled"
            />
          </el-form-item>
          <el-form-item prop="phone">
            <label class="field-label">手机号</label>
            <el-input
              v-model="form.phone"
              placeholder="请输入手机号（选填）"
              size="large"
              prefix-icon="Phone"
            />
          </el-form-item>
          <el-button
            type="primary"
            class="submit-btn"
            size="large"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
          <div class="form-footer">
            <span>已有账号？</span>
            <router-link to="/login">返回登录</router-link>
          </div>
        </el-form>
      </div>
      <div class="page-copyright">
        &copy; 2026 野草体育俱乐部管理平台
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, message: '密码长度不能少于3个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const handleRegister = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/api/user/register', form.value)
      if (res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      }
    } catch (e) {
      // handled by interceptor
    } finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.register-page {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* ---- 左侧背景区 ---- */
.register-left {
  flex: 1;
  position: relative;
  background: url('@/assets/login-bg.jpg') center/cover no-repeat;
  min-width: 0;
}

.brand-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(10, 40, 30, 0.82) 0%, rgba(15, 55, 50, 0.72) 50%, rgba(20, 70, 65, 0.65) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-content {
  text-align: center;
  color: #fff;
  padding: 40px;
}

.brand-logo {
  width: 72px;
  height: 72px;
  margin: 0 auto 20px;
  svg {
    width: 100%;
    height: 100%;
  }
}

.brand-name {
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 6px;
  margin: 0;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
}

.brand-divider {
  width: 48px;
  height: 3px;
  background: rgba(255, 255, 255, 0.6);
  margin: 20px auto;
  border-radius: 2px;
}

.brand-slogan {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 3px;
  margin: 0 0 36px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
  letter-spacing: 1px;
}

.feature-dot {
  width: 6px;
  height: 6px;
  background: #4ecdc4;
  border-radius: 50%;
  flex-shrink: 0;
}

/* ---- 右侧表单区 ---- */
.register-right {
  width: 480px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  padding: 40px 60px;
  position: relative;
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.form-header {
  margin-bottom: 28px;
  h2 {
    font-size: 26px;
    font-weight: 700;
    color: #1a2332;
    margin: 0 0 8px;
  }
  p {
    font-size: 14px;
    color: #8590a6;
    margin: 0;
  }
}

.field-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #3d4f5f;
  margin-bottom: 6px;
}

.register-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
  :deep(.el-input__wrapper) {
    padding: 4px 12px;
    border-radius: 8px;
    box-shadow: 0 0 0 1px #dcdfe6;
    transition: box-shadow 0.2s;
    &:hover {
      box-shadow: 0 0 0 1px #b0b8c1;
    }
    &.is-focus {
      box-shadow: 0 0 0 2px #1890ff;
    }
  }
  :deep(.el-input__inner) {
    height: 38px;
    font-size: 14px;
  }
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 6px;
  border-radius: 8px;
  background: #1a6b5a;
  border: none;
  margin-top: 4px;
  transition: background 0.25s;
  &:hover,
  &:focus {
    background: #1f8a72;
  }
  &:active {
    background: #145a4c;
  }
}

.form-footer {
  text-align: center;
  margin-top: 18px;
  font-size: 14px;
  color: #8590a6;
  a {
    color: #1a6b5a;
    text-decoration: none;
    font-weight: 500;
    margin-left: 4px;
    &:hover {
      text-decoration: underline;
    }
  }
}

.page-copyright {
  position: absolute;
  bottom: 24px;
  font-size: 12px;
  color: #c0c4cc;
}

@media (max-width: 900px) {
  .register-left {
    display: none;
  }
  .register-right {
    width: 100%;
  }
}
</style>
