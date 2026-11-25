<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="器材名称">
          <el-input v-model="searchForm.name" placeholder="请输入器材名称" clearable />
        </el-form-item>
        <el-form-item label="器材类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="正常" :value="1" />
            <el-option label="报废" :value="0" />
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
        <el-table-column prop="name" label="器材名称" />
        <el-table-column prop="type" label="器材类型" />
        <el-table-column prop="totalCount" label="总数量" />
        <el-table-column prop="availableCount" label="可用数量" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '报废' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 160 : 80">
          <template #default="{ row }">
            <template v-if="isAdmin">
              <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            </template>
            <el-button v-if="isUser && row.status === 1 && row.availableCount > 0" type="success" link @click="handleBorrow(row)">借用</el-button>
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
        <el-form-item label="器材名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入器材名称" />
        </el-form-item>
        <el-form-item label="器材类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 180px">
            <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="总数量">
          <el-input-number v-model="form.totalCount" :min="0" />
        </el-form-item>
        <el-form-item label="可用数量">
          <el-input-number v-model="form.availableCount" :min="0" />
        </el-form-item>
        <el-form-item label="器材图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <img v-if="form.image" :src="getImageUrl(form.image)" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">报废</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 用户借用对话框 -->
    <el-dialog title="器材借用" v-model="borrowDialogVisible" width="480px" destroy-on-close>
      <el-form ref="borrowFormRef" :model="borrowForm" :rules="borrowRules" label-width="90px">
        <el-form-item label="器材">
          <el-input :value="borrowForm.equipmentName" disabled />
        </el-form-item>
        <el-form-item label="可用数量">
          <el-input :value="borrowForm.availableCount" disabled />
        </el-form-item>
        <el-form-item label="借用数量" prop="borrowCount">
          <el-input-number v-model="borrowForm.borrowCount" :min="1" :max="borrowForm.availableCount" />
        </el-form-item>
        <el-form-item label="借用时间" prop="borrowTime">
          <el-date-picker v-model="borrowForm.borrowTime" type="datetime" placeholder="选择借用时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="归还时间" prop="returnTime">
          <el-date-picker v-model="borrowForm.returnTime" type="datetime" placeholder="选择归还时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="borrowForm.remark" type="textarea" :rows="2" placeholder="借用用途说明（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitBorrow">提交借用</el-button>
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

const typeOptions = ['球类', '健身器械', '防护装备', '训练辅助', '其他']

const searchForm = ref({ name: '', type: '', status: null })

const form = ref({
  id: null, name: '', type: '', totalCount: 0,
  availableCount: 0, image: '', description: '', status: 1
})

const rules = {
  name: [{ required: true, message: '请输入器材名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择器材类型', trigger: 'change' }]
}

const getImageUrl = (path) => path ? (path.startsWith('http') ? path : path) : ''

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const borrowDialogVisible = ref(false)
const borrowFormRef = ref(null)
const borrowForm = ref({ equipmentId: null, equipmentName: '', availableCount: 0, borrowCount: 1, borrowTime: '', returnTime: '', remark: '' })
const borrowRules = {
  borrowCount: [{ required: true, message: '请输入借用数量', trigger: 'change' }],
  borrowTime: [{ required: true, message: '请选择借用时间', trigger: 'change' }],
  returnTime: [{ required: true, message: '请选择归还时间', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/equipment/list', {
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
    id: null, name: '', type: '', totalCount: 0,
    availableCount: 0, image: '', description: '', status: 1
  }
  dialogTitle.value = '新增器材'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑器材'
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/equipment', form.value)
    } else {
      await request.post('/api/equipment', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该器材吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/equipment/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleImageSuccess = (res) => {
  if (res.code === 200) {
    form.value.image = res.data
  }
}

const handleBorrow = (row) => {
  borrowForm.value = {
    equipmentId: row.id, equipmentName: row.name, availableCount: row.availableCount,
    borrowCount: 1, borrowTime: '', returnTime: '', remark: ''
  }
  borrowDialogVisible.value = true
}

const fmtDt = (d) => {
  const dt = new Date(d)
  const pad = (n) => String(n).padStart(2, '0')
  return `${dt.getFullYear()}-${pad(dt.getMonth() + 1)}-${pad(dt.getDate())} ${pad(dt.getHours())}:${pad(dt.getMinutes())}:${pad(dt.getSeconds())}`
}

const handleSubmitBorrow = () => {
  borrowFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.post('/api/equipmentBorrow', {
        equipmentId: borrowForm.value.equipmentId,
        userId: user.id,
        borrowCount: borrowForm.value.borrowCount,
        borrowTime: fmtDt(borrowForm.value.borrowTime),
        returnTime: fmtDt(borrowForm.value.returnTime),
        remark: borrowForm.value.remark,
        status: 0
      })
      ElMessage.success('借用申请提交成功，请等待审核')
      borrowDialogVisible.value = false
      loadData()
    } catch (e) {}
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
</style>
