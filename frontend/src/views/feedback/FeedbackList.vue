<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待处理" :value="0" />
            <el-option label="已回复" :value="1" />
            <el-option label="已关闭" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
          <el-button v-if="isUser" type="primary" plain @click="handleAdd"><el-icon><Plus /></el-icon> 提交反馈</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column v-if="isAdmin" prop="userName" label="用户" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reply" label="回复" show-overflow-tooltip />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 160 : 80">
          <template #default="{ row }">
            <el-button v-if="isAdmin && row.status === 0" type="primary" link @click="handleReply(row)">回复</el-button>
            <el-button v-if="isAdmin" type="danger" link @click="handleDelete(row)">删除</el-button>
            <el-button v-if="isUser" type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 回复对话框 -->
    <el-dialog title="回复反馈" v-model="replyDialogVisible" width="600px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="反馈标题">
          <el-input :model-value="currentFeedback.title" disabled />
        </el-form-item>
        <el-form-item label="反馈内容">
          <el-input :model-value="currentFeedback.content" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitReply">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 新增反馈对话框 -->
    <el-dialog title="提交反馈" v-model="addDialogVisible" width="600px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入反馈标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="addForm.content" type="textarea" :rows="5" placeholder="请输入反馈内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmitAdd">提 交</el-button>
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
const replyDialogVisible = ref(false)
const currentFeedback = ref({})
const replyContent = ref('')

const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = ref({ title: '', content: '' })
const addRules = {
  title: [{ required: true, message: '请输入反馈标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const searchForm = ref({ status: null })

const statusText = (s) => ({ 0: '待处理', 1: '已回复', 2: '已关闭' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'success', 2: 'info' }[s] || 'info')

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    if (isUser.value) {
      params.userId = user.id
    }
    const res = await request.get('/api/feedback/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { status: null }
  pageNum.value = 1
  loadData()
}

const handleReply = (row) => {
  currentFeedback.value = { ...row }
  replyContent.value = ''
  replyDialogVisible.value = true
}

const handleSubmitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  await request.put('/api/feedback/reply', {
    id: currentFeedback.value.id,
    reply: replyContent.value,
    replyBy: user.id
  })
  ElMessage.success('回复成功')
  replyDialogVisible.value = false
  loadData()
}

const handleAdd = () => {
  addForm.value = { title: '', content: '' }
  addDialogVisible.value = true
}

const handleSubmitAdd = () => {
  addFormRef.value.validate(async (valid) => {
    if (!valid) return
    await request.post('/api/feedback', {
      ...addForm.value,
      userId: user.id
    })
    ElMessage.success('反馈提交成功')
    addDialogVisible.value = false
    loadData()
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该反馈记录吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/feedback/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>
