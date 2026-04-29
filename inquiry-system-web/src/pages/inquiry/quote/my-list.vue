<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的询价</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @row-dblclick="handleRowDblclick">
        <el-table-column prop="sheetNo" label="询价单号" width="160" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="originCity" label="出发地" width="100" />
        <el-table-column prop="destCity" label="目的地" width="100" />
        <el-table-column prop="quoteDeadline" label="报价截止" width="160" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.hasQuoted ? 'success' : 'warning'">
              {{ row.hasQuoted ? '已报价' : '未报价' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="hasBtnPerm('inquiry:quote:create')"
              type="primary"
              link
              @click="handleQuote(row)"
            >
              {{ row.hasQuoted ? '修改报价' : '立即报价' }}
            </el-button>
            <el-button v-else type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 报价弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="询价单号">
          <span>{{ currentSheet.sheetNo }}</span>
        </el-form-item>
        <el-form-item label="基础运费">
          <el-input-number v-model="form.baseFreight" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="燃油附加费">
          <el-input-number v-model="form.fuelSurcharge" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="保价费">
          <el-input-number v-model="form.insuranceFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="送货上门费">
          <el-input-number v-model="form.deliveryFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="温控附加费">
          <el-input-number v-model="form.tempControlFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="易碎品附加费">
          <el-input-number v-model="form.fragileFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="偏远地区附加费">
          <el-input-number v-model="form.remoteFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="其他费用">
          <el-input-number v-model="form.otherFee" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="其他费用名称">
          <el-input v-model="form.otherFeeName" placeholder="如：装卸费、等候费等" />
        </el-form-item>
        <el-form-item label="承诺时效(小时)">
          <el-input-number v-model="form.transitTime" :min="0" />
        </el-form-item>
        <el-form-item label="报价备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交报价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getMySheets, submitQuote } from '@/api/inquiryQuote'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('提交报价')
const currentSheet = ref<any>({})

const form = ref<any>({
  sheetId: null,
  carrierId: null,
  baseFreight: 0,
  fuelSurcharge: 0,
  insuranceFee: 0,
  deliveryFee: 0,
  tempControlFee: 0,
  fragileFee: 0,
  remoteFee: 0,
  otherFee: 0,
  otherFeeName: '',
  transitTime: 24,
  remark: ''
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await getMySheets()
    tableData.value = res || []
  } finally {
    loading.value = false
  }
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

function handleView(row: any) {
  // 查看询价单详情（可扩展）
  ElMessage.info('查看询价单详情')
}

function handleQuote(row: any) {
  currentSheet.value = row
  dialogTitle.value = row.hasQuoted ? '修改报价' : '提交报价'
  form.value = {
    sheetId: row.sheetId,
    carrierId: row.carrierId || null,
    baseFreight: 0,
    fuelSurcharge: 0,
    insuranceFee: 0,
    deliveryFee: 0,
    tempControlFee: 0,
    fragileFee: 0,
    remoteFee: 0,
    otherFee: 0,
    otherFeeName: '',
    transitTime: 24,
    remark: ''
  }
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('inquiry:quote:create')) {
    handleQuote(row)
  } else {
    handleView(row)
  }
}

async function handleSubmit() {
  await submitQuote(form.value)
  ElMessage.success('报价提交成功')
  dialogVisible.value = false
  loadData()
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
