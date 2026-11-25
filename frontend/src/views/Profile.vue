<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧头像区域 -->
      <el-col :span="8">
        <div class="content-area" style="text-align: center; padding: 40px 20px;">
          <el-avatar :size="120" :src="avatarUrl" class="profile-avatar">
            <el-icon :size="50"><User /></el-icon>
          </el-avatar>
          <h3 style="margin: 16px 0 4px;">{{ userInfo.nickname || userInfo.username }}</h3>
          <p style="color: #909399; font-size: 13px;">{{ roleName }}</p>
          <el-upload
            class="avatar-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            accept="image/*"
          >
            <el-button type="primary" style="margin-top: 20px;">
              <el-icon><Upload /></el-icon> 更换头像
            </el-button>
          </el-upload>
        </div>
      </el-col>

      <!-- 右侧信息区域 -->
      <el-col :span="16">
        <div class="content-area">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="80px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="用户名">
                  <el-input v-model="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="infoForm.gender">
                    <el-radio :label="0">男</el-radio>
                    <el-radio :label="1">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px; margin-top: 20px;">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请确认新密码" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="changePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane v-if="isUser" label="我的钱包" name="wallet">
              <div class="wallet-section">
                <div class="balance-card">
                  <div class="balance-label">账户余额</div>
                  <div class="balance-amount">¥ {{ balance }}</div>
                </div>
                <el-divider />
                <h4 style="margin-bottom: 16px;">充值</h4>
                <div class="quick-amounts">
                  <el-button v-for="amt in [50, 100, 200, 500, 1000, 2000]" :key="amt"
                    :type="rechargeForm.amount == amt ? 'primary' : 'default'"
                    @click="rechargeForm.amount = amt">¥{{ amt }}</el-button>
                </div>
                <el-form ref="rechargeFormRef" :model="rechargeForm" :rules="rechargeRules" label-width="100px" style="max-width: 500px; margin-top: 20px;">
                  <el-form-item label="充值金额" prop="amount">
                    <el-input-number v-model="rechargeForm.amount" :min="1" :max="50000" :precision="2" :step="100" style="width: 220px;" />
                  </el-form-item>
                  <el-form-item label="支付密码" prop="payPassword">
                    <el-input v-model="rechargeForm.payPassword" type="password" show-password placeholder="请输入支付密码" style="width: 220px;" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleRecharge">确认充值</el-button>
                  </el-form-item>
                </el-form>
                <el-divider />
                <h4 style="margin-bottom: 16px;">{{ hasPayPassword ? '修改支付密码' : '设置支付密码' }}</h4>
                <el-form ref="payPwdFormRef" :model="payPwdForm" :rules="payPwdRules" label-width="100px" style="max-width: 500px;">
                  <el-form-item label="登录密码" prop="loginPassword">
                    <el-input v-model="payPwdForm.loginPassword" type="password" show-password placeholder="验证登录密码" style="width: 220px;" />
                  </el-form-item>
                  <el-form-item label="支付密码" prop="payPassword">
                    <el-input v-model="payPwdForm.payPassword" type="password" show-password placeholder="设置6位支付密码" maxlength="6" style="width: 220px;" />
                  </el-form-item>
                  <el-form-item label="确认密码" prop="confirmPayPassword">
                    <el-input v-model="payPwdForm.confirmPayPassword" type="password" show-password placeholder="再次输入支付密码" maxlength="6" style="width: 220px;" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleSetPayPassword">{{ hasPayPassword ? '修改支付密码' : '设置支付密码' }}</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const activeTab = ref('info')
const userInfo = ref({})

const infoForm = ref({ nickname: '', phone: '', email: '', gender: 0 })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const infoFormRef = ref(null)
const pwdFormRef = ref(null)

const balance = ref('0.00')
const hasPayPassword = ref(false)
const rechargeForm = ref({ amount: 100, payPassword: '' })
const rechargeFormRef = ref(null)
const payPwdForm = ref({ loginPassword: '', payPassword: '', confirmPayPassword: '' })
const payPwdFormRef = ref(null)

const isUser = computed(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  return user.roleId === 3
})

/* 角色名称 */
const roleName = computed(() => {
  const map = { 1: '管理员', 2: '员工', 3: '用户' }
  return map[userInfo.value.roleId] || '用户'
})

/* 头像URL */
const avatarUrl = computed(() => {
  if (userInfo.value.avatar) {
    return userInfo.value.avatar.startsWith('http') ? userInfo.value.avatar : userInfo.value.avatar
  }
  return ''
})

const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

/* 密码确认校验 */
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else { callback() }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 3, message: '密码长度不能少于3个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/* 加载用户信息 */
const loadUserInfo = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.id) {
    const res = await request.get(`/api/user/info/${user.id}`)
    userInfo.value = res.data
    infoForm.value = { nickname: res.data.nickname, phone: res.data.phone, email: res.data.email, gender: res.data.gender }
    hasPayPassword.value = !!res.data.payPassword
  }
}

/* 保存个人信息 */
const saveInfo = () => {
  infoFormRef.value.validate(async (valid) => {
    if (!valid) return
    await request.put('/api/user', { id: userInfo.value.id, ...infoForm.value })
    ElMessage.success('修改成功')
    const updatedUser = { ...JSON.parse(localStorage.getItem('user')), ...infoForm.value }
    localStorage.setItem('user', JSON.stringify(updatedUser))
    loadUserInfo()
  })
}

/* 修改密码 */
const changePassword = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.put('/api/user/password', { id: String(userInfo.value.id), ...pwdForm.value })
      ElMessage.success('密码修改成功，请重新登录')
      localStorage.removeItem('user')
      window.location.href = '/login'
    } catch (e) {}
  })
}

/* 头像上传成功 */
const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarPath = response.data
    await request.put('/api/user/avatar', { id: String(userInfo.value.id), avatar: avatarPath })
    ElMessage.success('头像更新成功')
    const updatedUser = { ...JSON.parse(localStorage.getItem('user')), avatar: avatarPath }
    localStorage.setItem('user', JSON.stringify(updatedUser))
    window.dispatchEvent(new Event('avatar-updated'))
    loadUserInfo()
  }
}

/* 充值校验 */
const rechargeRules = {
  amount: [{ required: true, message: '请输入充值金额', trigger: 'blur' }],
  payPassword: [{ required: true, message: '请输入支付密码', trigger: 'blur' }]
}

const validatePayConfirm = (rule, value, callback) => {
  if (value !== payPwdForm.value.payPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else { callback() }
}

const payPwdRules = {
  loginPassword: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
  payPassword: [
    { required: true, message: '请输入支付密码', trigger: 'blur' },
    { min: 6, max: 6, message: '支付密码为6位', trigger: 'blur' }
  ],
  confirmPayPassword: [
    { required: true, message: '请确认支付密码', trigger: 'blur' },
    { validator: validatePayConfirm, trigger: 'blur' }
  ]
}

/* 加载余额 */
const loadBalance = async () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  if (user.id) {
    const res = await request.get(`/api/user/balance/${user.id}`)
    balance.value = parseFloat(res.data || 0).toFixed(2)
  }
}

/* 充值 */
const handleRecharge = () => {
  rechargeFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.post('/api/user/recharge', {
        id: String(userInfo.value.id),
        amount: String(rechargeForm.value.amount),
        payPassword: rechargeForm.value.payPassword
      })
      ElMessage.success('充值成功')
      rechargeForm.value.payPassword = ''
      loadBalance()
      window.dispatchEvent(new Event('balance-updated'))
    } catch (e) {}
  })
}

/* 设置/修改支付密码 */
const handleSetPayPassword = () => {
  payPwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.put('/api/user/payPassword', {
        id: String(userInfo.value.id),
        loginPassword: payPwdForm.value.loginPassword,
        payPassword: payPwdForm.value.payPassword
      })
      ElMessage.success('支付密码设置成功')
      hasPayPassword.value = true
      payPwdForm.value = { loginPassword: '', payPassword: '', confirmPayPassword: '' }
    } catch (e) {}
  })
}

onMounted(() => {
  loadUserInfo()
  if (isUser.value) {
    loadBalance()
  }
})
</script>

<style lang="scss" scoped>
.profile-container { padding: 0; }
.profile-avatar { background: #1890ff; }
.avatar-uploader { display: inline-block; }
.wallet-section { padding: 10px 0; }
.balance-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 30px;
  color: #fff;
  display: inline-block;
  min-width: 280px;
}
.balance-label { font-size: 14px; opacity: 0.85; margin-bottom: 8px; }
.balance-amount { font-size: 36px; font-weight: 700; letter-spacing: 1px; }
.quick-amounts {
  margin-bottom: 16px;
  .el-button { margin-bottom: 8px; }
}
</style>
