<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>承运商管理</span>
          <el-button v-if="hasBtnPerm('base:carrier:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增承运商
          </el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="编码/名称" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.carrierType" placeholder="全部类型" clearable>
            <el-option label="专线物流" :value="1" />
            <el-option label="快递" :value="2" />
            <el-option label="三方平台" :value="3" />
            <el-option label="个体司机" :value="4" />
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
        <el-table-column prop="carrierCode" label="承运商编码" />
        <el-table-column prop="carrierName" label="承运商名称" />
        <el-table-column prop="carrierType" label="类型">
          <template #default="{ row }">
            {{ carrierTypeMap[row.carrierType] || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" />
        <el-table-column prop="contactPhone" label="联系电话" />
        <el-table-column prop="cooperationStatus" label="合作状态">
          <template #default="{ row }">
            <el-tag :type="cooperationStatusType[row.cooperationStatus]">
              {{ cooperationStatusMap[row.cooperationStatus] || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="评级" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('base:carrier:update')"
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
                      v-if="hasBtnPerm('base:carrier:delete')"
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

    <!-- 新增/编辑弹窗 -->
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
        <el-form-item label="承运商编码" prop="carrierCode">
          <el-input v-model="form.carrierCode" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="承运商名称" prop="carrierName">
          <el-input v-model="form.carrierName" />
        </el-form-item>
        <el-form-item label="类型" prop="carrierType">
          <el-select v-model="form.carrierType">
            <el-option label="专线物流" :value="1" />
            <el-option label="快递" :value="2" />
            <el-option label="三方平台" :value="3" />
            <el-option label="个体司机" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="合作状态" prop="cooperationStatus">
          <el-select v-model="form.cooperationStatus">
            <el-option label="潜在" :value="1" />
            <el-option label="合作中" :value="2" />
            <el-option label="暂停" :value="3" />
            <el-option label="黑名单" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="dialogMode !== 'view'" type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗（含车辆/线路） -->
    <el-dialog v-model="detailVisible" title="承运商详情" width="800px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="编码">{{ detailData.carrier?.carrierCode }}</el-descriptions-item>
            <el-descriptions-item label="名称">{{ detailData.carrier?.carrierName }}</el-descriptions-item>
            <el-descriptions-item label="类型">{{ carrierTypeMap[detailData.carrier?.carrierType] }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ detailData.carrier?.contactName }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ detailData.carrier?.contactPhone }}</el-descriptions-item>
            <el-descriptions-item label="评级">{{ detailData.carrier?.rating }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="车辆档案" name="vehicle">
          <el-button v-if="hasBtnPerm('base:carrier:update')" type="primary" size="small" @click="handleAddVehicle">新增车辆</el-button>
          <el-table :data="detailData.vehicleList" stripe class="mt-2">
            <el-table-column prop="plateNumber" label="车牌号" />
            <el-table-column prop="vehicleType" label="车型" />
            <el-table-column prop="loadCapacity" label="载重(kg)" />
            <el-table-column prop="volumeCapacity" label="容积(m³)" />
            <el-table-column v-if="hasBtnPerm('base:carrier:update')" label="操作" width="150">
              <template #default="{ row }">
                <el-button type="danger" link @click="handleDeleteVehicle(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="线路覆盖" name="route">
          <el-button v-if="hasBtnPerm('base:carrier:update')" type="primary" size="small" @click="handleAddRoute">新增线路</el-button>
          <el-table :data="detailData.routeList" stripe class="mt-2">
            <el-table-column prop="originCity" label="出发地" />
            <el-table-column prop="destCity" label="目的地" />
            <el-table-column prop="transitTime" label="时效(小时)" />
            <el-table-column prop="basePrice" label="基准价" />
            <el-table-column v-if="hasBtnPerm('base:carrier:update')" label="操作" width="150">
              <template #default="{ row }">
                <el-button type="danger" link @click="handleDeleteRoute(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import {
  getCarrierList, createCarrier, updateCarrier, deleteCarrier,
  getCarrierDetail, getCarrierVehicleList, createCarrierVehicle, deleteCarrierVehicle,
  getCarrierRouteList, createCarrierRoute, deleteCarrierRoute
} from '@/api/carrier'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)

const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const formRef = ref<any>(null)
const form = reactive<any>({
  id: undefined,
  carrierCode: '',
  carrierName: '',
  carrierType: 1,
  contactName: '',
  contactPhone: '',
  address: '',
  cooperationStatus: 1,
})

const activeTab = ref('basic')
const detailData = ref<any>({ carrier: {}, vehicleList: [], routeList: [] })
const currentCarrierId = ref(0)

const searchForm = ref({
  keyword: '',
  carrierType: null as number | null
})

const cooperationStatusType: Record<number, string> = { 1: 'info', 2: 'success', 3: 'warning', 4: 'danger' }

const carrierTypeMap: Record<number, string> = { 1: '专线物流', 2: '快递', 3: '三方平台', 4: '个体司机' }

const cooperationStatusMap: Record<number, string> = { 1: '潜在', 2: '合作中', 3: '暂停', 4: '黑名单' }

async function loadData() {
  loading.value = true
  try {
    const res: any = await getCarrierList({
      current: currentPage.value,
      size: 10,
      keyword: searchForm.value.keyword,
      carrierType: searchForm.value.carrierType
    })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.value = { keyword: '', carrierType: null }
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
  form.carrierCode = ''
  form.carrierName = ''
  form.carrierType = 1
  form.contactName = ''
  form.contactPhone = ''
  form.address = ''
  form.cooperationStatus = 1
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新增承运商'
  resetForm()
  dialogVisible.value = true
}

function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '承运商详情'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleEdit(row: any) {
  if (!hasBtnPerm('base:carrier:update')) {
    handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑承运商'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('base:carrier:update') && row.isDeleted === 0) {
    handleEdit(row)
  } else {
    handleView(row)
  }
}

async function handleSave() {
  try {
    if (dialogMode.value === 'create') {
      await createCarrier({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateCarrier({ ...form })
      ElMessage.success('编辑成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function handleDetail(row: any) {
  currentCarrierId.value = row.id
  const res: any = await getCarrierDetail(row.id)
  detailData.value = res || { carrier: row, vehicleList: [], routeList: [] }
  detailVisible.value = true
  activeTab.value = 'basic'
}

async function handleMoreAction(command: string, row: any) {
  switch (command) {
    case 'view':
      await handleDetail(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该承运商？', '提示', { type: 'warning' })
    await deleteCarrier(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleAddVehicle() {
  ElMessage.info('车辆新增功能开发中')
}

async function handleDeleteVehicle(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该车辆？', '提示', { type: 'warning' })
    await deleteCarrierVehicle(row.id)
    ElMessage.success('删除成功')
    const res: any = await getCarrierVehicleList(currentCarrierId.value)
    detailData.value.vehicleList = res || []
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleAddRoute() {
  ElMessage.info('线路新增功能开发中')
}

async function handleDeleteRoute(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该线路？', '提示', { type: 'warning' })
    await deleteCarrierRoute(row.id)
    ElMessage.success('删除成功')
    const res: any = await getCarrierRouteList(currentCarrierId.value)
    detailData.value.routeList = res || []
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
  .mt-2 {
    margin-top: 16px;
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
