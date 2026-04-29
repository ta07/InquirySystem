<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>比价分析</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-descriptions :column="3" border v-if="data.sheetNo">
        <el-descriptions-item label="询价单号">{{ data.sheetNo }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ data.title }}</el-descriptions-item>
        <el-descriptions-item label="路线">{{ data.originCity }} → {{ data.destCity }}</el-descriptions-item>
      </el-descriptions>

      <el-row :gutter="20" class="summary" v-if="data.summary">
        <el-col :span="6">
          <el-statistic title="最低报价" :value="data.summary.lowestAmount" precision="2" suffix="元" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="最高报价" :value="data.summary.highestAmount" precision="2" suffix="元" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="平均报价" :value="data.summary.avgAmount" precision="2" suffix="元" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="报价家数" :value="data.summary.quoteCount" />
        </el-col>
      </el-row>

      <el-table :data="data.quoteList" stripe class="quote-table">
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="carrierName" label="承运商" />
        <el-table-column prop="rating" label="评级" width="80" />
        <el-table-column prop="totalAmount" label="总报价" width="120">
          <template #default="{ row }">
            <span :class="row.isLowest ? 'lowest' : ''">{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="baseFreight" label="基础运费" width="120" />
        <el-table-column prop="fuelSurcharge" label="燃油附加" width="120" />
        <el-table-column prop="transitTime" label="时效(小时)" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button
              v-if="hasBtnPerm('inquiry:compare:select')"
              type="success"
              size="small"
              @click="handleSelect(row)"
            >选标</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getCompareData } from '@/api/compare'
import { selectBid } from '@/api/bid'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const data = ref<any>({})

async function loadData() {
  const sheetId = route.params.sheetId
  const res: any = await getCompareData(Number(sheetId))
  data.value = res || {}
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

async function handleSelect(row: any) {
  await selectBid({
    sheetId: data.value.sheetId,
    carrierId: row.carrierId,
    quoteId: row.quoteId,
    bidAmount: row.totalAmount
  })
  ElMessage.success('选标成功')
  router.push('/inquiry/bid')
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
  .summary {
    margin: 20px 0;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }
  .quote-table {
    margin-top: 20px;
  }
  .lowest {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
