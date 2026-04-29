<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>运输订单</span>
          <el-button v-if="hasBtnPerm('order:manage:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新建订单
          </el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="订单编号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待发货" :value="1" />
            <el-option label="运输中" :value="2" />
            <el-option label="已到达" :value="3" />
            <el-option label="已签收" :value="4" />
            <el-option label="已取消" :value="5" />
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
        <el-table-column prop="orderNo" label="订单编号" width="160" />
        <el-table-column prop="carrierName" label="承运商" />
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="{ row }">
            {{ row.totalAmount }} 元
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status] || 'info'">
              {{ statusMap[row.status] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="发货日期" width="160" />
        <el-table-column prop="arrivalDate" label="到达日期" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('order:manage:update')"
                type="primary"
                link
                @click="handleEdit(row)"
              >编辑</el-button>
              <el-button
                v-else
                type="primary"
                link
                @click="handleView(row)"
              >查看</el-button>
              <el-dropdown trigger="click" @command="(cmd: string) => handleMoreAction(cmd, row)">
                <el-button type="primary" link>
                  更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="view">查看详情</el-dropdown-item>
                    <el-dropdown-item
                      v-if="hasBtnPerm('order:manage:delete')"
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

    <!-- 详情/新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        label-width="100px"
        :disabled="dialogMode === 'view'"
      >
        <el-form-item label="订单编号" prop="orderNo">
          <el-input v-model="form.orderNo" disabled />
        </el-form-item>
        <el-form-item label="承运商" prop="carrierId">
          <el-select v-model="form.carrierId">
            <el-option v-for="item in carrierList" :key="item.id" :label="item.carrierName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单金额" prop="totalAmount">
          <el-input-number v-model="form.totalAmount" :precision="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="待发货" :value="1" />
            <el-option label="运输中" :value="2" />
            <el-option label="已到达" :value="3" />
            <el-option label="已签收" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="dialogMode !== 'view'" type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getOrderList, createOrder, updateOrder, deleteOrder } from '@/api/order'
import { getCarrierList } from '@/api/carrier'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const carrierList = ref<any[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const formRef = ref<any>(null)
const form = reactive<any>({
  id: undefined,
  orderNo: 'AUTO',
  carrierId: null,
  totalAmount: 0,
  status: 1,
  remark: '',
})

const statusType: Record<number, string> = {
  1: 'info', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger'
}

const statusMap: Record<number, string> = {
  1: '待发货', 2: '运输中', 3: '已到达', 4: '已签收', 5: '已取消'
}

const searchForm = ref({
  keyword: '',
  status: null as number | null
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await getOrderList({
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

async function loadCarriers() {
  const res: any = await getCarrierList({ current: 1, size: 1000 })
  carrierList.value = res.records || []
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

function resetForm() {
  form.id = undefined
  form.orderNo = 'AUTO'
  form.carrierId = null
  form.totalAmount = 0
  form.status = 1
  form.remark = ''
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新建订单'
  resetForm()
  dialogVisible.value = true
}

function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '订单详情'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleEdit(row: any) {
  if (!hasBtnPerm('order:manage:update')) {
    handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑订单'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('order:manage:update') && row.isDeleted === 0) {
    handleEdit(row)
  } else {
    handleView(row)
  }
}

async function handleSave() {
  try {
    if (dialogMode.value === 'create') {
      await createOrder({ ...form })
      ElMessage.success('创建成功')
    } else {
      await updateOrder({ ...form })
      ElMessage.success('编辑成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function handleMoreAction(command: string, row: any) {
  switch (command) {
    case 'view':
      handleView(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该订单？删除后数据将标记为已删除。', '提示', { type: 'warning' })
    await deleteOrder(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

onMounted(() => {
  loadData()
  loadCarriers()
})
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
