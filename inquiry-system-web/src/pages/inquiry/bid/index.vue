<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>中标管理</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @row-dblclick="handleRowDblclick">
        <el-table-column prop="sheetNo" label="询价单号" width="160" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="originCity" label="出发地" width="100" />
        <el-table-column prop="destCity" label="目的地" width="100" />
        <el-table-column prop="carrierName" label="中标承运商" />
        <el-table-column prop="bidAmount" label="中标金额" width="120">
          <template #default="{ row }">
            {{ row.bidAmount }} 元
          </template>
        </el-table-column>
        <el-table-column prop="bidTime" label="中标时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="hasBtnPerm('inquiry:bid:create-order')"
              type="primary"
              size="small"
              @click="handleCreateOrder(row)"
            >生成订单</el-button>
            <el-button v-else type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])

async function loadData() {
  loading.value = true
  try {
    const res: any = await request.get('/v1/inquiry/sheet/list', {
      params: { current: 1, size: 1000, status: 7 }
    })
    tableData.value = (res.records || []).map((item: any) => ({
      ...item,
      carrierName: '-',
      bidAmount: '-',
      bidTime: '-'
    }))
  } finally {
    loading.value = false
  }
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

function handleView(row: any) {
  router.push(`/inquiry/sheet/detail/${row.id}`)
}

function handleRowDblclick(row: any) {
  handleView(row)
}

function handleCreateOrder(row: any) {
  router.push(`/order/manage?sheetId=${row.id}`)
  ElMessage.info('请前往订单管理生成运输订单')
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
