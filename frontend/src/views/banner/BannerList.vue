<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="已禁用" :value="0" />
            <el-option label="已启用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
          <el-button type="primary" plain @click="handleAdd"><el-icon><Plus /></el-icon> 新增</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="图片" width="160">
          <template #default="{ row }">
            <img v-if="row.image" :src="getImageUrl(row.image)" class="table-img" />
            <span v-else style="color: #909399;">未上传</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="linkUrl" label="跳转链接" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入轮播图标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="轮播图描述文字" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <img v-if="form.image" :src="getImageUrl(form.image)" class="upload-preview" />
            <div v-else class="upload-icon">
              <el-icon :size="28"><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
          <div class="upload-tip">建议尺寸 1200×400，支持 JPG/PNG</div>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.linkUrl" placeholder="点击轮播图跳转的页面路径，如 /user/activity/list" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="排序号">
              <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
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

const user = JSON.parse(localStorage.getItem('user') || '{}')

const searchForm = ref({ title: '', status: null })

const form = ref({
  id: null, title: '', description: '', image: '', linkUrl: '', sortOrder: 0, status: 1
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

const getImageUrl = (path) => path ? (path.startsWith('http') ? path : path) : ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/banner/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { title: '', status: null }
  pageNum.value = 1
  loadData()
}

const handleAdd = () => {
  form.value = { id: null, title: '', description: '', image: '', linkUrl: '', sortOrder: 0, status: 1, createBy: user.id }
  dialogTitle.value = '新增轮播图'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑轮播图'
  dialogVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/banner', form.value)
    } else {
      form.value.createBy = user.id
      await request.post('/api/banner', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该轮播图吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/banner/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleImageSuccess = (res) => {
  if (res.code === 200) {
    form.value.image = res.data
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.table-img { width: 140px; height: 48px; object-fit: cover; border-radius: 4px; }
.upload-preview { width: 300px; height: 100px; object-fit: cover; border-radius: 6px; }
.upload-icon { width: 300px; height: 100px; border: 1px dashed #d9d9d9; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px; font-size: 13px; color: #8c939d; border-radius: 6px; cursor: pointer; }
.upload-icon:hover { border-color: #1890ff; color: #1890ff; }
.upload-tip { font-size: 12px; color: #909399; margin-top: 6px; }
</style>
