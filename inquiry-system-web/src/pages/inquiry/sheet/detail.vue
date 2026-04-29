<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>询价单详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-descriptions :column="3" border v-if="detail">
        <el-descriptions-item label="询价单编号">{{ detail.sheetNo }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType[detail.status] || 'info'">{{ statusMap[detail.status] || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="出发地">{{ detail.originCity }}</el-descriptions-item>
        <el-descriptions-item label="目的地">{{ detail.destCity }}</el-descriptions-item>
        <el-descriptions-item label="报价截止">{{ detail.quoteDeadline }}</el-descriptions-item>
        <el-descriptions-item label="总重量">{{ detail.totalWeight }} kg</el-descriptions-item>
        <el-descriptions-item label="总体积">{{ detail.totalVolume }} m³</el-descriptions-item>
        <el-descriptions-item label="时效等级">{{ deliveryTypeMap[detail.deliveryType] }}</el-descriptions-item>
      </el-descriptions>

      <div class="actions" v-if="detail">
        <el-button v-if="detail.status === 1" type="primary" @click="handleSubmit">提交审批</el-button>
        <el-button v-if="detail.status === 2" type="primary" @click="handleApprove">审批</el-button>
        <el-button v-if="detail.status === 3" type="primary" @click="handlePublish">发布询价</el-button>
        <el-button v-if="detail.status === 4" type="warning" @click="handleClose">截止报价</el-button>
        <el-button v-if="detail.status === 5" type="success" @click="handleCompare">开始比价</el-button>
        <el-button type="danger" @click="handleAbort">废标</el-button>
      </div>
    </el-card>

    <el-dialog v-model="approveVisible" title="审批" width="400px">
      <el-form>
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approveStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="handleApproveSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSheetDetail, submitSheet, approveSheet, publishSheet, closeSheet, abortSheet } from '@/api/inquirySheet'

const route = useRoute()
const router = useRouter()
const detail = ref<any>({})
const approveVisible = ref(false)
const approveForm = ref({ sheetId: 0, approveStatus: 1, remark: '' })

const statusType: Record<number, string> = {
  1: 'info', 2: 'warning', 3: 'success', 4: 'primary', 5: 'warning',
  6: 'primary', 7: 'success', 8: 'danger', 9: 'info', 10: 'danger', 11: 'success'
}

const statusMap: Record<number, string> = {
  1: '草稿', 2: '待审批', 3: '审批通过', 4: '询价中', 5: '报价截止',
  6: '比价中', 7: '已中标', 8: '已驳回', 9: '已流标', 10: '已废标', 11: '已生成订单'
}

const deliveryTypeMap: Record<number, string> = { 1: '经济型', 2: '标准型', 3: '特快型', 4: '冷链型' }

async function loadData() {
  const id = route.params.id
  const res: any = await getSheetDetail(Number(id))
  detail.value = res || {}
}

async function handleSubmit() {
  await submitSheet(detail.value.id)
  ElMessage.success('提交成功')
  loadData()
}

function handleApprove() {
  approveForm.value = { sheetId: detail.value.id, approveStatus: 1, remark: '' }
  approveVisible.value = true
}

async function handleApproveSubmit() {
  await approveSheet(approveForm.value)
  ElMessage.success('审批完成')
  approveVisible.value = false
  loadData()
}

async function handlePublish() {
  await ElMessageBox.confirm('确认发布询价？', '提示')
  await publishSheet(detail.value.id)
  ElMessage.success('发布成功')
  loadData()
}

async function handleClose() {
  await ElMessageBox.confirm('确认截止报价？', '提示')
  await closeSheet(detail.value.id)
  ElMessage.success('截止成功')
  loadData()
}

function handleCompare() {
  router.push(`/inquiry/compare/${detail.value.id}`)
}

async function handleAbort() {
  const reason = await ElMessageBox.prompt('请输入废标原因', '废标', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '废标原因不能为空',
    type: 'warning'
  })
  await abortSheet(detail.value.id, reason.value)
  ElMessage.success('已废标')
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
  .actions {
    margin-top: 20px;
    text-align: center;
  }
}
</style>
