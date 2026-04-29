<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>货品管理</span>
          <el-button v-if="hasBtnPerm('base:goods:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增货品
          </el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="编码/名称/品牌" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable>
            <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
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
        <el-table-column prop="goodsCode" label="货品编码" />
        <el-table-column prop="goodsName" label="货品名称" />
        <el-table-column prop="brand" label="品牌" />
        <el-table-column prop="spec" label="规格" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="weight" label="重量(kg)" />
        <el-table-column prop="volume" label="体积(m³)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '有效' : '无效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('base:goods:update')"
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
                      v-if="hasBtnPerm('base:goods:delete')"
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
        :rules="formRules"
        label-width="100px"
        :disabled="dialogMode === 'view'"
      >
        <el-form-item label="货品编码" prop="goodsCode">
          <el-input v-model="form.goodsCode" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="货品名称" prop="goodsName">
          <el-input v-model="form.goodsName" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId">
            <el-option v-for="item in categoryList" :key="item.id" :label="item.categoryName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="form.brand" />
        </el-form-item>
        <el-form-item label="规格" prop="spec">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="重量(kg)" prop="weight">
          <el-input-number v-model="form.weight" :precision="3" />
        </el-form-item>
        <el-form-item label="体积(m³)" prop="volume">
          <el-input-number v-model="form.volume" :precision="4" />
        </el-form-item>
        <el-form-item label="参考单价" prop="referencePrice">
          <el-input-number v-model="form.referencePrice" :precision="4" />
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
import { getGoodsList, createGoods, updateGoods, deleteGoods, getGoodsCategoryList } from '@/api/goods'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const categoryList = ref<any[]>([])

const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const dialogTitle = ref('')
const formRef = ref<any>(null)
const form = reactive<any>({
  id: undefined,
  goodsCode: '',
  goodsName: '',
  categoryId: null,
  brand: '',
  spec: '',
  unit: '',
  weight: 0,
  volume: 0,
  referencePrice: 0,
})

const formRules = {
  goodsCode: [{ required: true, message: '请输入货品编码', trigger: 'blur' }],
  goodsName: [{ required: true, message: '请输入货品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
}

const searchForm = ref({
  keyword: '',
  categoryId: null as number | null
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await getGoodsList({
      current: currentPage.value,
      size: 10,
      keyword: searchForm.value.keyword,
      categoryId: searchForm.value.categoryId
    })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  const res: any = await getGoodsCategoryList()
  categoryList.value = res || []
}

function resetSearch() {
  searchForm.value = { keyword: '', categoryId: null }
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
  form.goodsCode = ''
  form.goodsName = ''
  form.categoryId = null
  form.brand = ''
  form.spec = ''
  form.unit = ''
  form.weight = 0
  form.volume = 0
  form.referencePrice = 0
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新增货品'
  resetForm()
  dialogVisible.value = true
}

function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '货品详情'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleEdit(row: any) {
  if (!hasBtnPerm('base:goods:update')) {
    handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑货品'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('base:goods:update') && row.isDeleted === 0) {
    handleEdit(row)
  } else {
    handleView(row)
  }
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (dialogMode.value === 'create') {
      await createGoods({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateGoods({ ...form })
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
    await ElMessageBox.confirm('确认删除该货品？删除后数据将标记为已删除。', '提示', { type: 'warning' })
    await deleteGoods(row.id)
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
  loadCategories()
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
