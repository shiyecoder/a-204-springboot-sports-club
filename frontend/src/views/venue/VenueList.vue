<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="场地名称">
          <el-input v-model="searchForm.name" placeholder="请输入场地名称" clearable />
        </el-form-item>
        <el-form-item label="场地类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="维护中" :value="0" />
            <el-option label="可用" :value="1" />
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
        <el-table-column prop="name" label="场地名称" />
        <el-table-column prop="type" label="场地类型" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="capacity" label="容量" />
        <el-table-column label="费用(元/小时)">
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
            <el-button v-if="isUser && row.status === 1" type="success" link @click="handleReserve(row)">预约</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="场地名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入场地名称" />
        </el-form-item>
        <el-form-item label="场地类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="请输入场地位置" />
        </el-form-item>
        <el-form-item label="容量">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="费用">
          <el-input-number v-model="form.fee" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="场地图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <img v-if="form.image" :src="getImageUrl(form.image)" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入场地描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 180px">
            <el-option label="维护中" :value="0" />
            <el-option label="可用" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 用户预约对话框（含支付） -->
    <el-dialog title="场地预约" v-model="reserveDialogVisible" width="520px" destroy-on-close>
      <el-form ref="reserveFormRef" :model="reserveForm" :rules="reserveRules" label-width="90px">
        <el-form-item label="场地">
          <el-input :value="reserveForm.venueName" disabled />
        </el-form-item>
        <el-form-item label="单价">
          <span style="color: #e6a23c; font-weight: 600;">¥{{ reserveForm.feePerHour }} / 小时</span>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="reserveForm.startTime" type="datetime" placeholder="选择开始时间" style="width: 100%" @change="calcAmount" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="reserveForm.endTime" type="datetime" placeholder="选择结束时间" style="width: 100%" @change="calcAmount" />
        </el-form-item>
        <el-form-item label="预计费用">
          <div class="reserve-amount">¥ {{ reserveAmount }}</div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="reserveForm.remark" type="textarea" :rows="2" placeholder="预约用途说明（选填）" />
        </el-form-item>
        <el-form-item v-if="parseFloat(reserveAmount) > 0" label="支付密码" prop="payPassword">
          <el-input v-model="reserveForm.payPassword" type="password" show-password placeholder="请输入6位支付密码" maxlength="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="reserveLoading" @click="handleSubmitReserve">
          {{ parseFloat(reserveAmount) > 0 ? '确认支付' : '提交预约' }}
        </el-button>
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

const typeOptions = ['篮球场', '足球场', '羽毛球场', '游泳池', '健身房', '瑜伽室', '跑道']

const searchForm = ref({ name: '', type: '', status: null })

const form = ref({
  id: null, name: '', type: '', location: '', capacity: 50,
  fee: 0, image: '', description: '', status: 1
})

const rules = {
  name: [{ required: true, message: '请输入场地名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择场地类型', trigger: 'change' }]
}

const statusText = (s) => ({ 0: '维护中', 1: '可用' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'success' }[s] || 'info')

const getImageUrl = (path) => path ? (path.startsWith('http') ? path : path) : ''

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const reserveDialogVisible = ref(false)
const reserveFormRef = ref(null)
const reserveForm = ref({ venueId: null, venueName: '', feePerHour: 0, startTime: '', endTime: '', remark: '', payPassword: '' })
const reserveAmount = ref('0.00')
const reserveLoading = ref(false)
const reserveRules = {
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  payPassword: [{ required: true, message: '请输入支付密码', trigger: 'blur' }]
}

const calcAmount = () => {
  const s = reserveForm.value.startTime
  const e = reserveForm.value.endTime
  if (s && e) {
    const start = new Date(s).getTime()
    const end = new Date(e).getTime()
    if (end > start) {
      const hours = Math.ceil((end - start) / 3600000 * 100) / 100
      reserveAmount.value = (hours * reserveForm.value.feePerHour).toFixed(2)
      return
    }
  }
  reserveAmount.value = '0.00'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/venue/list', {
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
    id: null, name: '', type: '', location: '', capacity: 50,
    fee: 0, image: '', description: '', status: 1, createBy: user.id
  }
  dialogTitle.value = '新增场地'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑场地'
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/venue', form.value)
    } else {
      form.value.createBy = user.id
      await request.post('/api/venue', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该场地吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/venue/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleImageSuccess = (res) => {
  if (res.code === 200) {
    form.value.image = res.data
  }
}

const handleReserve = (row) => {
  reserveForm.value = { venueId: row.id, venueName: row.name, feePerHour: row.fee || 0, startTime: '', endTime: '', remark: '', payPassword: '' }
  reserveAmount.value = '0.00'
  reserveDialogVisible.value = true
}

const formatDateTime = (d) => {
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth() + 1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}:${pad(dt.getSeconds())}`
}

const handleSubmitReserve = () => {
  reserveFormRef.value.validate(async (valid) => {
    if (!valid) return
    reserveLoading.value = true
    try {
      await request.post('/api/venueReservation/reserve', {
        venueId: String(reserveForm.value.venueId),
        userId: String(user.id),
        startTime: formatDateTime(reserveForm.value.startTime),
        endTime: formatDateTime(reserveForm.value.endTime),
        remark: reserveForm.value.remark,
        payPassword: reserveForm.value.payPassword
      })
      ElMessage.success(parseFloat(reserveAmount.value) > 0 ? '支付成功，预约完成' : '预约成功，请等待审核')
      reserveDialogVisible.value = false
      window.dispatchEvent(new Event('balance-updated'))
    } catch (e) {} finally {
      reserveLoading.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.upload-preview { width: 120px; height: 120px; object-fit: cover; border-radius: 4px; }
.upload-icon { width: 120px; height: 120px; border: 1px dashed #d9d9d9; display: flex; align-items: center; justify-content: center; font-size: 28px; color: #8c939d; border-radius: 4px; cursor: pointer; }
.upload-icon:hover { border-color: #1890ff; }
.reserve-amount { color: #e6a23c; font-size: 22px; font-weight: 700; }
</style>
