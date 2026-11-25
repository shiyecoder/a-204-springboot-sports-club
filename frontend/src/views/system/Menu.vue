<template>
  <div>
    <!-- 操作按钮区域 -->
    <div class="search-area">
      <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增菜单</el-button>
    </div>

    <!-- 菜单树形表格 -->
    <div class="content-area">
      <el-table :data="tableData" row-key="id" stripe default-expand-all v-loading="loading">
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="icon" label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由地址" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="orderNum" label="排序" />
        <el-table-column label="显示">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">{{ row.visible === 1 ? '显示' : '隐藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" placeholder="请选择上级菜单" clearable style="width: 180px">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="m in parentMenus" :key="m.id" :label="m.menuName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="路由地址">
          <el-input v-model="form.path" placeholder="请输入路由地址" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="是否显示">
          <el-radio-group v-model="form.visible">
            <el-radio :label="1">显示</el-radio>
            <el-radio :label="0">隐藏</el-radio>
          </el-radio-group>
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
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'
import { formatTime } from '../../utils/time'
import { ElMessage, ElMessageBox } from 'element-plus'

/* 加载状态 */
const loading = ref(false)
/* 菜单树形表格数据 */
const tableData = ref([])
/* 对话框是否可见 */
const dialogVisible = ref(false)
/* 对话框标题 */
const dialogTitle = ref('')
/* 表单引用 */
const formRef = ref(null)

/* 菜单表单 */
const form = ref({ id: null, menuName: '', parentId: 0, orderNum: 0, path: '', component: '', icon: '', visible: 1, status: 1 })

/* 表单校验规则 */
const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/* 获取所有菜单作为上级菜单选项（扁平化处理） */
const parentMenus = computed(() => {
  const flatten = (list) => {
    let result = []
    list.forEach(m => {
      result.push(m)
      if (m.children) result.push(...flatten(m.children))
    })
    return result
  }
  return flatten(tableData.value)
})

/* 加载菜单树数据 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/menu/list')
    tableData.value = res.data || []
  } finally { loading.value = false }
}

/* 打开新增对话框 */
const handleAdd = () => {
  form.value = { id: null, menuName: '', parentId: 0, orderNum: 0, path: '', component: '', icon: '', visible: 1, status: 1 }
  dialogTitle.value = '新增菜单'
  dialogVisible.value = true
}

/* 打开编辑对话框 */
const handleEdit = (row) => {
  form.value = { ...row }
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

/* 提交表单（新增或编辑） */
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/api/menu', form.value)
    } else {
      await request.post('/api/menu', form.value)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  })
}

/* 删除菜单 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该菜单吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/menu/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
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
</style>
