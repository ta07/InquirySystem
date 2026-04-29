<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理（只读）</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe row-key="id">
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="menuCode" label="权限标识" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="component" label="组件路径" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 1 ? 'primary' : row.menuType === 2 ? 'success' : 'warning'">
              {{ row.menuType === 1 ? '目录' : row.menuType === 2 ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 菜单详情弹窗（只读） -->
    <el-dialog
      v-model="dialogVisible"
      title="菜单详情"
      width="600px"
      destroy-on-close
    >
      <el-form
        :model="formData"
        label-width="100px"
        disabled
      >
        <el-form-item label="菜单名称">
          <el-input v-model="formData.menuName" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="formData.menuCode" />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-radio-group v-model="formData.menuType">
            <el-radio :label="1">目录</el-radio>
            <el-radio :label="2">菜单</el-radio>
            <el-radio :label="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="formData.path" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="formData.component" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="formData.icon" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])

// 弹窗相关
const dialogVisible = ref(false)
const formData = reactive<any>({
  id: undefined,
  menuName: '',
  menuCode: '',
  menuType: 2,
  path: '',
  component: '',
  icon: '',
  sort: 0,
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await request.get('/v1/system/menu/list')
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

function rowClassName({ row }: { row: any }) {
  return row.isDeleted === 1 ? 'deleted-row' : ''
}

function handleView(row: any) {
  Object.assign(formData, row)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  handleView(row)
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
