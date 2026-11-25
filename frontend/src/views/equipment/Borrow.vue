<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="器材">
          <el-select v-model="searchForm.equipmentId" placeholder="请选择器材" clearable style="width: 180px">
            <el-option v-for="item in equipmentList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="借用中" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="已拒绝" :value="3" />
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
        <el-table-column prop="equipmentName" label="器材名称" />
        <el-table-column v-if="isAdmin" prop="userName" label="借用用户" />
        <el-table-column prop="borrowCount" label="借用数量" />
        <el-table-column label="借用时间">
          <template #default="{ row }">{{ formatTime(row.borrowTime) }}</template>
        </el-table-column>
        <el-table-column label="归还时间">
          <template #default="{ row }">{{ formatTime(row.returnTime) }}</template>
        </el-table-column>
        <el-table-column label="实际归还时间">
          <template #default="{ row }">{{ row.actualReturnTime ? formatTime(row.actualReturnTime) : '-' }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 240 : 100">
          <template #default="{ row }">
            <el-button v-if="isAdmin && row.status === 0" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="isAdmin && row.status === 0" type="warning" link @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="handleReturn(row)">归还</el-button>
            <el-button v-if="isAdmin" type="danger" link @click="handleDelete(row)">删除</el-button>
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
const equipmentList = ref([])

const searchForm = ref({ equipmentId: null, status: null })

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const statusText = (s) => ({ 0: '待审核', 1: '借用中', 2: '已归还', 3: '已拒绝' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')

const loadEquipmentList = async () => {
  const res = await request.get('/api/equipment/list', { params: { pageNum: 1, pageSize: 1000 } })
  equipmentList.value = res.data.list || []
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    if (isUser.value) {
      params.userId = user.id
    }
    const res = await request.get('/api/equipmentBorrow/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { equipmentId: null, status: null }
  pageNum.value = 1
  loadData()
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过该借用申请吗？', '提示', { type: 'info' }).then(async () => {
    await request.put('/api/equipmentBorrow', { id: row.id, status: 1 })
    ElMessage.success('审批通过')
    loadData()
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm('确认拒绝该借用申请吗？', '提示', { type: 'warning' }).then(async () => {
    await request.put('/api/equipmentBorrow', { id: row.id, status: 3 })
    ElMessage.success('已拒绝')
    loadData()
  }).catch(() => {})
}

const handleReturn = (row) => {
  ElMessageBox.confirm('确认该器材已归还吗？', '提示', { type: 'info' }).then(async () => {
    await request.put('/api/equipmentBorrow', {
      id: row.id, status: 2, actualReturnTime: new Date().toISOString()
    })
    ElMessage.success('归还成功')
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该借用记录吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/equipmentBorrow/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadEquipmentList()
  loadData()
})
</script>
