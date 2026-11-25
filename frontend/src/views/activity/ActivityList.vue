<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.name" placeholder="请输入活动名称" clearable />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="已取消" :value="0" />
            <el-option label="报名中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
          <el-button v-if="isAdmin" type="primary" plain @click="handleAdd"><el-icon><Plus /></el-icon> 新增</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="name" label="活动名称" />
        <el-table-column prop="type" label="活动类型" />
        <el-table-column label="开始时间">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="结束时间">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" />
        <el-table-column label="人数">
          <template #default="{ row }">{{ row.currentMembers }}/{{ row.maxMembers }}</template>
        </el-table-column>
        <el-table-column label="费用">
          <template #default="{ row }">¥{{ row.fee }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 160 : 80">
          <template #default="{ row }">
            <template v-if="isAdmin">
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </template>
            <el-button v-if="isUser && row.status === 1" type="success" link @click="handleSignUp(row)">报名</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页区域 -->
      <div class="pagination-area">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 报名支付对话框 -->
    <el-dialog title="活动报名" v-model="signUpDialogVisible" width="460px" destroy-on-close>
      <div class="pay-dialog">
        <div class="pay-info">
          <div class="pay-row"><span class="pay-label">活动名称</span><span>{{ signUpActivity.name }}</span></div>
          <div class="pay-row"><span class="pay-label">活动时间</span><span>{{ formatTime(signUpActivity.startTime) }}</span></div>
          <div class="pay-row"><span class="pay-label">活动地点</span><span>{{ signUpActivity.location }}</span></div>
          <el-divider />
          <div class="pay-row pay-total">
            <span class="pay-label">报名费用</span>
            <span class="pay-amount">¥ {{ (signUpActivity.fee || 0).toFixed(2) }}</span>
          </div>
        </div>
        <div v-if="signUpActivity.fee > 0" style="margin-top: 20px;">
          <el-form ref="signUpFormRef" :model="signUpForm" :rules="signUpRules">
            <el-form-item label="支付密码" prop="payPassword">
              <el-input v-model="signUpForm.payPassword" type="password" show-password placeholder="请输入6位支付密码" maxlength="6" />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="signUpDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="signUpLoading" @click="handleConfirmSignUp">
          {{ signUpActivity.fee > 0 ? '确认支付' : '确认报名' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" />
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="人数上限">
          <el-input-number v-model="form.maxMembers" :min="1" />
        </el-form-item>
        <el-form-item label="费用">
          <el-input-number v-model="form.fee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="活动图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <img v-if="form.image" :src="getImageUrl(form.image)" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 180px">
            <el-option label="已取消" :value="0" />
            <el-option label="报名中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/time'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)

const typeOptions = ['篮球', '足球', '羽毛球', '游泳', '健身', '瑜伽', '跑步', '其他']

const searchForm = ref({ name: '', type: '', status: null })

const form = ref({
  id: null, name: '', type: '', startTime: '', endTime: '',
  location: '', maxMembers: 50, fee: 0, image: '', description: '', status: 1
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }]
}

const statusText = (s) => ({ 0: '已取消', 1: '报名中', 2: '进行中', 3: '已结束' }[s] || '未知')
const statusType = (s) => ({ 0: 'info', 1: 'success', 2: 'primary', 3: 'danger' }[s] || 'info')

const getImageUrl = (path) => path ? (path.startsWith('http') ? path : path) : ''

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/activity/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { name: '', type: '', status: null }
  pageNum.value = 1
  loadData()
}

const handleAdd = () => {
  form.value = {
    id: null, name: '', type: '', startTime: '', endTime: '',
    location: '', maxMembers: 50, fee: 0, image: '', description: '', status: 1, createBy: user.id
  }
  dialogTitle.value = '新增活动'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑活动'
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/activity', form.value)
    } else {
      form.value.createBy = user.id
      await request.post('/api/activity', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该活动吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/activity/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleImageSuccess = (res) => {
  if (res.code === 200) {
    form.value.image = res.data
  }
}

const signUpDialogVisible = ref(false)
const signUpActivity = ref({})
const signUpForm = ref({ payPassword: '' })
const signUpFormRef = ref(null)
const signUpLoading = ref(false)
const signUpRules = { payPassword: [{ required: true, message: '请输入支付密码', trigger: 'blur' }] }

const handleSignUp = (row) => {
  signUpActivity.value = row
  signUpForm.value = { payPassword: '' }
  signUpDialogVisible.value = true
}

const handleConfirmSignUp = async () => {
  if (signUpActivity.value.fee > 0 && signUpFormRef.value) {
    const valid = await signUpFormRef.value.validate().catch(() => false)
    if (!valid) return
  }
  signUpLoading.value = true
  try {
    await request.post('/api/activityRegistration/signUp', {
      activityId: String(signUpActivity.value.id),
      userId: String(user.id),
      payPassword: signUpForm.value.payPassword
    })
    ElMessage.success(signUpActivity.value.fee > 0 ? '支付成功，报名完成' : '报名成功，请等待审核')
    signUpDialogVisible.value = false
    window.dispatchEvent(new Event('balance-updated'))
    loadData()
  } catch (e) {} finally {
    signUpLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.upload-preview { width: 120px; height: 120px; object-fit: cover; border-radius: 4px; }
.upload-icon { width: 120px; height: 120px; border: 1px dashed #d9d9d9; display: flex; align-items: center; justify-content: center; font-size: 28px; color: #8c939d; border-radius: 4px; cursor: pointer; }
.upload-icon:hover { border-color: #1890ff; }
.pay-dialog .pay-info { background: #f5f7fa; border-radius: 8px; padding: 20px; }
.pay-dialog .pay-row { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 14px; color: #606266; }
.pay-dialog .pay-row:last-child { margin-bottom: 0; }
.pay-dialog .pay-label { color: #909399; }
.pay-dialog .pay-total { font-size: 16px; font-weight: 600; }
.pay-dialog .pay-amount { color: #e6a23c; font-size: 22px; font-weight: 700; }
</style>
