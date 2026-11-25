<template>
  <div>
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="场地名称">
          <el-select v-model="searchForm.venueId" placeholder="请选择场地" clearable style="width: 180px">
            <el-option v-for="item in venueList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="已完成" :value="4" />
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
        <el-table-column prop="venueName" label="场地名称" />
        <el-table-column v-if="isAdmin" prop="userName" label="预约用户" />
        <el-table-column label="预约开始时间">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="预约结束时间">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <el-table-column label="支付金额">
          <template #default="{ row }">
            <span v-if="row.amount > 0" style="color: #e6a23c; font-weight: 600;">¥{{ row.amount }}</span>
            <span v-else style="color: #909399;">免费</span>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" :width="isAdmin ? 200 : 100">
          <template #default="{ row }">
            <el-button v-if="isAdmin && row.status === 0" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="isAdmin && row.status === 0" type="warning" link @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="isUser && (row.status === 0 || row.status === 1)" type="warning" link @click="handleCancel(row)">取消</el-button>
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

const venueList = ref([])

const searchForm = ref({ venueId: null, status: null })

const user = JSON.parse(localStorage.getItem('user') || '{}')
const isAdmin = computed(() => user.roleId === 1 || user.roleId === 2)
const isUser = computed(() => user.roleId === 3)

const statusText = (s) => ({ 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消', 4: '已完成' }[s] || '未知')
const statusType = (s) => ({ 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'primary' }[s] || 'info')

const loadVenueList = async () => {
  try {
    const res = await request.get('/api/venue/list', { params: { pageNum: 1, pageSize: 1000 } })
    venueList.value = res.data.list || []
  } catch (e) {
    console.error('加载场地列表失败', e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value }
    if (isUser.value) {
      params.userId = user.id
    }
    const res = await request.get('/api/venueReservation/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = { venueId: null, status: null }
  pageNum.value = 1
  loadData()
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确认通过该预约申请吗？', '提示', { type: 'warning' }).then(async () => {
    await request.put('/api/venueReservation', { ...row, status: 1 })
    ElMessage.success('审核通过')
    loadData()
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.confirm('确认拒绝该预约申请吗？', '提示', { type: 'warning' }).then(async () => {
    await request.put('/api/venueReservation', { ...row, status: 2 })
    ElMessage.success('已拒绝')
    loadData()
  }).catch(() => {})
}

const handleCancel = (row) => {
  const tip = row.amount > 0 ? `取消后将退还 ¥${row.amount}，确认取消吗？` : '确认取消该预约吗？'
  ElMessageBox.confirm(tip, '取消预约', { type: 'warning' }).then(async () => {
    await request.put('/api/venueReservation', { id: row.id, status: 3 })
    ElMessage.success(row.amount > 0 ? '已取消，费用已退还至余额' : '已取消')
    window.dispatchEvent(new Event('balance-updated'))
    loadData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该预约记录吗？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/api/venueReservation/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadVenueList()
  loadData()
})
</script>

<style scoped>
</style>
