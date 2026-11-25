<template>
  <div>
    <!-- 操作按钮区域 -->
    <div class="search-area">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增角色</el-button>
    </div>

    <!-- 角色数据表格 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleKey" label="角色标识" />
        <el-table-column prop="description" label="描述" />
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
            <el-button type="success" link @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页组件 -->
      <div class="pagination-area">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper" :total="total" v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]" @size-change="loadData" @current-change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑角色对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" />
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

    <!-- 分配菜单对话框 -->
    <el-dialog title="分配菜单" v-model="menuDialogVisible" width="500px" destroy-on-close>
      <el-tree ref="menuTreeRef" :data="menuTreeData" show-checkbox node-key="id" :default-checked-keys="checkedMenuIds" :props="{ label: 'menuName', children: 'children' }" />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSaveMenus">确 定</el-button>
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
/* 角色表格数据 */
const tableData = ref([])
/* 数据总数 */
const total = ref(0)
/* 当前页码 */
const pageNum = ref(1)
/* 每页条数 */
const pageSize = ref(10)
/* 新增/编辑对话框是否可见 */
const dialogVisible = ref(false)
/* 对话框标题 */
const dialogTitle = ref('')
/* 表单引用 */
const formRef = ref(null)
/* 分配菜单对话框是否可见 */
const menuDialogVisible = ref(false)
/* 菜单树引用 */
const menuTreeRef = ref(null)
/* 菜单树数据 */
const menuTreeData = ref([])
/* 已选中的菜单ID */
const checkedMenuIds = ref([])
/* 当前分配菜单的角色ID */
const currentRoleId = ref(null)

/* 角色表单 */
const form = ref({ id: null, roleName: '', roleKey: '', description: '', status: 1 })

/* 表单校验规则 */
const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

/* 加载角色列表数据（角色数据量较少，后端直接返回全部列表） */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/role/list')
    tableData.value = res.data || []
    total.value = tableData.value.length
  } finally { loading.value = false }
}

/* 打开新增对话框 */
const handleAdd = () => {
  form.value = { id: null, roleName: '', roleKey: '', description: '', status: 1 }
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

/* 打开编辑对话框 */
const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑角色'
  dialogVisible.value = true
}

/* 提交表单（新增或编辑） */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/role', form.value)
    } else {
      await request.post('/api/role', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/* 删除角色 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该角色吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/role/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/* 过滤菜单树中的"菜单管理"选项 */
const filterMenuTree = (menus) => {
  return menus.filter(m => m.menuName !== '菜单管理').map(m => ({
    ...m,
    children: m.children ? filterMenuTree(m.children) : []
  }))
}

/* 打开分配菜单对话框 */
const handleAssignMenu = async (row) => {
  currentRoleId.value = row.id
  /* 获取所有菜单数据 */
  const menuRes = await request.get('/api/menu/list')
  menuTreeData.value = filterMenuTree(menuRes.data || [])
  /* 获取当前角色已分配的菜单ID */
  const idsRes = await request.get(`/api/roleMenu/${row.id}`)
  checkedMenuIds.value = idsRes.data || []
  menuDialogVisible.value = true
}

/* 保存菜单分配 */
const handleSaveMenus = async () => {
  const checkedKeys = menuTreeRef.value.getCheckedKeys()
  const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  await request.post('/api/roleMenu/assign', { roleId: currentRoleId.value, menuIds })
  ElMessage.success('菜单分配成功')
  menuDialogVisible.value = false
}

/* 页面加载时获取数据 */
onMounted(() => { loadData() })
</script>

<style scoped>
/* 搜索区域样式 */
.search-area {
  background: #fff;
  padding: 20px;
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
