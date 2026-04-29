<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>部门管理</span>
          <el-button v-if="hasBtnPerm('system:dept:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增部门
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe row-key="id" default-expand-all>
        <el-table-column prop="deptName" label="部门名称" />
        <el-table-column prop="deptCode" label="部门编码" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('system:dept:update')"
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
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <el-tag v-else type="info" effect="plain">已删除</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 部门详情/新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        :disabled="dialogMode === 'view'"
      >
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="formData.deptCode" placeholder="请输入部门编码" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="dialogMode !== 'view'" type="primary" @click="handleSubmit">{{ dialogMode === 'create' ? '确认' : '保存' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])

const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const dialogTitle = ref('新增部门')
const formRef = ref<any>(null)
const formData = reactive<any>({
  id: undefined,
  deptName: '',
  deptCode: '',
  sort: 0,
})

const formRules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  deptCode: [{ required: true, message: '请输入部门编码', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await request.get('/v1/system/dept/list')
    tableData.value = buildTree(res || [])
  } finally {
    loading.value = false
  }
}

function buildTree(list: any[]) {
  const map: Record<number, any> = {}
  const tree: any[] = []
  list.forEach(item => { map[item.id] = { ...item, children: [] } })
  list.forEach(item => {
    if (item.parentId && item.parentId !== 0 && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      tree.push(map[item.id])
    }
  })
  return tree
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

function resetForm() {
  formData.id = undefined
  formData.deptName = ''
  formData.deptCode = ''
  formData.sort = 0
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新增部门'
  resetForm()
  dialogVisible.value = true
}

function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '部门详情'
  Object.assign(formData, row)
  dialogVisible.value = true
}

function handleEdit(row: any) {
  if (!hasBtnPerm('system:dept:update')) {
    handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑部门'
  Object.assign(formData, row)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('system:dept:update') && row.isDeleted === 0) {
    handleEdit(row)
  } else {
    handleView(row)
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    if (dialogMode.value === 'create') {
      await request.post('/v1/system/dept/create', { ...formData })
      ElMessage.success('新增成功')
    } else {
      await request.post('/v1/system/dept/update', { ...formData })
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
    await ElMessageBox.confirm('确认删除该部门？', '提示', { type: 'warning' })
    await request.post(`/v1/system/dept/delete/${row.id}`)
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
