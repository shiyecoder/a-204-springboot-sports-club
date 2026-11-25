<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="searchForm.memberLevel" placeholder="请选择等级" clearable style="width: 180px">
            <el-option label="普通" :value="0" />
            <el-option label="银牌" :value="1" />
            <el-option label="金牌" :value="2" />
            <el-option label="钻石" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格区域 -->
    <div class="content-area">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="会员等级">
          <template #default="{ row }">
            <el-tag :type="levelType(row.memberLevel)">{{ levelText(row.memberLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog title="编辑会员信息" v-model="dialogVisible" width="450px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="会员等级">
          <el-select v-model="form.memberLevel" style="width: 180px">
            <el-option label="普通" :value="0" />
            <el-option label="银牌" :value="1" />
            <el-option label="金牌" :value="2" />
            <el-option label="钻石" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="积分">
          <el-input-number v-model="form.points" :min="0" />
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
import { ElMessage } from 'element-plus'

// 加载状态
const loading = ref(false)
// 表格数据
const tableData = ref([])
// 总条数
const total = ref(0)
// 当前页码
const pageNum = ref(1)
// 每页条数
const pageSize = ref(10)
// 对话框显示状态
const dialogVisible = ref(false)

// 搜索表单
const searchForm = ref({ username: '', memberLevel: null })

// 编辑表单
const form = ref({ id: null, memberLevel: 0, points: 0 })

// 等级文本映射
const levelText = (l) => ({ 0: '普通', 1: '银牌', 2: '金牌', 3: '钻石' }[l] || '普通')
// 等级标签颜色映射
const levelType = (l) => ({ 0: 'info', 1: '', 2: 'warning', 3: 'success' }[l] || 'info')

// 加载会员列表数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/member/list', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

// 重置搜索条件
const resetSearch = () => {
  searchForm.value = { username: '', memberLevel: null }
  pageNum.value = 1
  loadData()
}

// 编辑会员
const handleEdit = (row) => {
  form.value = { id: row.id, memberLevel: row.memberLevel, points: row.points }
  dialogVisible.value = true
}

// 提交编辑
const handleSubmit = async () => {
  await request.put('/api/member', form.value)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
})
</script>
