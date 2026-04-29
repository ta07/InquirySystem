<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>询价单管理</span>
          <el-button v-if="hasBtnPerm('inquiry:sheet:create')" type="primary" @click="$router.push('/inquiry/sheet/create')">
            <el-icon><Plus /></el-icon> 新建询价单
          </el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="单号/标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="草稿" :value="1" />
            <el-option label="待审批" :value="2" />
            <el-option label="审批通过" :value="3" />
            <el-option label="询价中" :value="4" />
            <el-option label="报价截止" :value="5" />
            <el-option label="比价中" :value="6" />
            <el-option label="已中标" :value="7" />
            <el-option label="已驳回" :value="8" />
            <el-option label="已流标" :value="9" />
            <el-option label="已废标" :value="10" />
            <el-option label="已生成订单" :value="11" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        @row-dblclick="handleRowDblclick"
        :row-class-name="rowClassName"
      >
        <el-table-column prop="sheetNo" label="询价单号" width="160" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="originCity" label="出发地" width="100" />
        <el-table-column prop="destCity" label="目的地" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status] || 'info'">
              {{ statusMap[row.status] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quoteDeadline" label="报价截止" width="160" />
        <el-table-column prop="totalWeight" label="总重量" width="100">
          <template #default="{ row }">
            {{ row.totalWeight }} kg
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
              <el-dropdown trigger="click" @command="(cmd: string) => handleMoreAction(cmd, row)">
                <el-button type="primary" link>
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="detail">查看详情</el-dropdown-item>
                    <el-dropdown-item
                      v-if="[1,8].includes(row.status) && hasBtnPerm('inquiry:sheet:update')"
                      command="edit"
                    >编辑</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 1 && hasBtnPerm('inquiry:sheet:submit')"
                      command="submit"
                    >提交</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 2 && hasBtnPerm('inquiry:sheet:approve')"
                      command="approve"
                    >审批</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 3 && hasBtnPerm('inquiry:sheet:publish')"
                      command="publish"
                    >发布</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 4 && hasBtnPerm('inquiry:sheet:close')"
                      command="close"
                    >截止</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 5 && hasBtnPerm('inquiry:sheet:compare')"
                      command="compare"
                    >比价</el-dropdown-item>
                    <el-dropdown-item
                      v-if="row.status === 6 && hasBtnPerm('inquiry:sheet:bid')"
                      command="bid"
                    >选标</el-dropdown-item>
                    <el-dropdown-item
                      v-if="[4,5,6].includes(row.status) && hasBtnPerm('inquiry:sheet:abort')"
                      command="abort"
                    >废标</el-dropdown-item>
                    <el-dropdown-item
                      v-if="[1,8,10].includes(row.status) && hasBtnPerm('inquiry:sheet:delete')"
                      command="delete"
                      divided
                    >删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <el-tag v-else type="info" effect="plain">已删除</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        background
        layout="prev, pager, next, jumper, ->, total"
        :total="total"
        :page-size="10"
        v-model:current-page="currentPage"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveVisible" title="审批" width="400px">
      <el-form :model="approveForm" label-width="80px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approveStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.remark" type="textarea" rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmApprove">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getSheetList, deleteSheet, submitSheet, approveSheet, publishSheet, closeSheet, abortSheet } from '@/api/inquirySheet'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)

const statusType: Record<number, string> = {
  1: 'info', 2: 'warning', 3: 'success', 4: 'primary', 5: 'warning',
  6: 'primary', 7: 'success', 8: 'danger', 9: 'info', 10: 'danger', 11: 'success'
}

const statusMap: Record<number, string> = {
  1: '草稿', 2: '待审批', 3: '审批通过', 4: '询价中', 5: '报价截止',
  6: '比价中', 7: '已中标', 8: '已驳回', 9: '已流标', 10: '已废标', 11: '已生成订单'
}

const searchForm = ref({
  keyword: '',
  status: null as number | null
})

const approveVisible = ref(false)
const approveForm = ref({
  sheetId: null as number | null,
  approveStatus: 1,
  remark: ''
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await getSheetList({
      current: currentPage.value,
      size: 10,
      keyword: searchForm.value.keyword,
      status: searchForm.value.status
    })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.value = { keyword: '', status: null }
  currentPage.value = 1
  loadData()
}

function handlePageChange(page: number) {
  currentPage.value = page
  loadData()
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

function rowClassName({ row }: { row: any }) {
  return row.isDeleted === 1 ? 'deleted-row' : ''
}

function handleRowDblclick(row: any) {
  handleDetail(row)
}

function handleDetail(row: any) {
  router.push(`/inquiry/sheet/detail/${row.id}`)
}

function handleEdit(row: any) {
  router.push(`/inquiry/sheet/edit/${row.id}`)
}

async function handleSubmit(row: any) {
  try {
    await ElMessageBox.confirm('确认提交审批？', '提示', { type: 'info' })
    await submitSheet(row.id)
    ElMessage.success('提交成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

function handleApprove(row: any) {
  approveForm.value = { sheetId: row.id, approveStatus: 1, remark: '' }
  approveVisible.value = true
}

async function confirmApprove() {
  if (!approveForm.value.sheetId) return
  await approveSheet({
    sheetId: approveForm.value.sheetId,
    approveStatus: approveForm.value.approveStatus,
    remark: approveForm.value.remark
  })
  ElMessage.success('审批完成')
  approveVisible.value = false
  loadData()
}

async function handlePublish(row: any) {
  try {
    await ElMessageBox.confirm('确认发布询价？发布后承运商可查看并报价', '提示', { type: 'info' })
    await publishSheet(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleClose(row: any) {
  try {
    await ElMessageBox.confirm('确认截止报价？截止后不再接受新报价', '提示', { type: 'warning' })
    await closeSheet(row.id)
    ElMessage.success('已截止报价')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

function handleCompare(row: any) {
  router.push(`/inquiry/compare/${row.id}`)
}

function handleBid(row: any) {
  router.push(`/inquiry/bid/${row.id}`)
}

async function handleAbort(row: any) {
  try {
    const reason = await ElMessageBox.prompt('请输入废标原因', '废标', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '废标原因不能为空'
    })
    await abortSheet(row.id, reason.value)
    ElMessage.success('废标成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleMoreAction(command: string, row: any) {
  switch (command) {
    case 'detail':
      handleDetail(row)
      break
    case 'edit':
      handleEdit(row)
      break
    case 'submit':
      await handleSubmit(row)
      break
    case 'approve':
      handleApprove(row)
      break
    case 'publish':
      await handlePublish(row)
      break
    case 'close':
      await handleClose(row)
      break
    case 'compare':
      handleCompare(row)
      break
    case 'bid':
      handleBid(row)
      break
    case 'abort':
      await handleAbort(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该询价单？删除后数据将标记为已删除。', '提示', { type: 'warning' })
    await deleteSheet(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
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
  .search-form {
    margin-bottom: 16px;
  }
  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>

<style lang="scss">
.el-table .deleted-row {
  background-color: #f5f7fa !important;
  color: #909399 !important;

  td {
    background-color: #f5f7fa !important;
  }
}
</style>
