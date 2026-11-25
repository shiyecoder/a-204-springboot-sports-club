<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
          <el-button type="primary" plain @click="handleAdd"><el-icon><Plus /></el-icon> 新增</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="roleName" label="角色" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPwd(row)">重置密码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页组件 -->
      <div class="pagination-area">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper" :total="total" v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username" v-if="!form.id">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="0">男</el-radio>
            <el-radio :label="1">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 180px">
            <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { ref, onMounted } from 'vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/time'
import { ElMessage, ElMessageBox } from 'element-plus'

/* 加载状态 */
const loading = ref(false)
/* 表格数据 */
const tableData = ref([])
/* 数据总数 */
const total = ref(0)
/* 当前页码 */
const pageNum = ref(1)
/* 每页条数 */
const pageSize = ref(10)
/* 对话框是否可见 */
const dialogVisible = ref(false)
/* 对话框标题 */
const dialogTitle = ref('')
/* 表单引用 */
const formRef = ref(null)
/* 角色列表 */
const roleList = ref([])

/* 搜索表单 */
const searchForm = ref({ username: '', phone: '', status: null })
/* 新增/编辑表单 */
const form = ref({ id: null, username: '', nickname: '', phone: '', email: '', gender: 0, roleId: null, status: 1 })

/* 表单校验规则 */
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/* 加载用户列表数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/user/list', { params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value } })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

/* 加载角色列表 */
const loadRoles = async () => {
  const res = await request.get('/api/role/list')
  roleList.value = res.data || []
}

/* 重置搜索条件 */
const resetSearch = () => {
  searchForm.value = { username: '', phone: '', status: null }
  pageNum.value = 1
  loadData()
}

/* 打开新增对话框 */
const handleAdd = () => {
  form.value = { id: null, username: '', nickname: '', phone: '', email: '', gender: 0, roleId: null, status: 1 }
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

/* 打开编辑对话框 */
const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑用户'
  dialogVisible.value = true
}

/* 提交表单（新增或编辑） */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/user', form.value)
    } else {
      await request.post('/api/user', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/* 删除用户 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该用户吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/user/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/* 重置用户密码为123456 */
const handleResetPwd = (row) => {
  ElMessageBox.confirm('确认将该用户密码重置为123456吗？', '提示', { type: 'warning' }).then(async () => {
    await request.put(`/api/user/resetPassword/${row.id}`)
    ElMessage.success('密码已重置')
  }).catch(() => {})
}

/* 页面加载时获取数据 */
onMounted(() => { loadData(); loadRoles() })
</script>

<style scoped>
/* 搜索区域样式 */
.search-area {
  background: #fff;
  padding: 20px 20px 0;
  margin-bottom: 16px;
  border-radius: 4px;
}
/* 内容区域样式 */
.content-area {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}
/* 分页区域样式 */
.pagination-area {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
