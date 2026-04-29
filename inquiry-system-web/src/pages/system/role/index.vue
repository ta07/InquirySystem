<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button v-if="hasBtnPerm('system:role:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增角色
          </el-button>
        </div>
      </template>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        @row-dblclick="handleRowDblclick"
        :row-class-name="rowClassName"
      >
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="roleDesc" label="角色描述" />
        <el-table-column prop="roleSort" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" :effect="row.isDeleted === 1 ? 'plain' : 'light'">
              {{ row.status === 1 ? '有效' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('system:role:update')"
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
                      command="delete"
                      :disabled="isSuperAdmin(row)"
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
    </el-card>

    <!-- 角色详情/新增/编辑弹窗 -->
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
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="formData.roleCode" placeholder="请输入角色编码" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="角色描述" prop="roleDesc">
          <el-input v-model="formData.roleDesc" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="排序" prop="roleSort">
          <el-input-number v-model="formData.roleSort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">有效</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="权限配置" v-if="dialogMode !== 'create'">
          <el-tree
            ref="treeRef"
            :data="menuTreeData"
            :props="defaultProps"
            show-checkbox
            node-key="id"
            :disabled="dialogMode === 'view'"
            style="max-height: 300px; overflow-y: auto;"
          />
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
import { getRoleList, deleteRole, createRole, updateRole, getRoleMenus, assignRoleMenus } from '@/api/role'
import { getMenuList } from '@/api/menu'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])

// 弹窗相关
const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const dialogTitle = ref('新增角色')
const formRef = ref<any>(null)
const formData = reactive<any>({
  id: undefined,
  roleName: '',
  roleCode: '',
  roleDesc: '',
  roleSort: 0,
  status: 1,
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
}

const menuTreeData = ref<any[]>([])
const treeRef = ref<any>(null)
const defaultProps = {
  children: 'children',
  label: 'menuName',
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await getRoleList()
    tableData.value = res || []
  } finally {
    loading.value = false
  }
}

function isSuperAdmin(row: any) {
  return row.roleCode === 'super_admin'
}

// 按钮权限判断
function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

function rowClassName({ row }: { row: any }) {
  return row.isDeleted === 1 ? 'deleted-row' : ''
}

// 重置表单
function resetForm() {
  formData.id = undefined
  formData.roleName = ''
  formData.roleCode = ''
  formData.roleDesc = ''
  formData.roleSort = 0
  formData.status = 1
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新增角色'
  resetForm()
  dialogVisible.value = true
}

function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '角色详情'
  Object.assign(formData, row)
  loadRoleMenus(row.id)
  dialogVisible.value = true
}

function handleEdit(row: any) {
  if (!hasBtnPerm('system:role:update')) {
    handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑角色'
  Object.assign(formData, row)
  loadRoleMenus(row.id)
  dialogVisible.value = true
}

async function loadRoleMenus(roleId: number) {
  try {
    const [menus, roleMenuIds]: any = await Promise.all([
      getMenuList(),
      getRoleMenus(roleId),
    ])
    menuTreeData.value = buildTree(menus || [])
    setTimeout(() => {
      treeRef.value?.setCheckedKeys(roleMenuIds || [])
    }, 100)
  } catch (e: any) {
    menuTreeData.value = []
  }
}

function handleRowDblclick(row: any) {
  if (hasBtnPerm('system:role:update') && row.isDeleted === 0) {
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
      await createRole({ ...formData })
      ElMessage.success('新增成功')
    } else {
      await updateRole({ ...formData })
      // 保存权限配置
      const checkedKeys = treeRef.value?.getCheckedKeys() || []
      const halfCheckedKeys = treeRef.value?.getHalfCheckedKeys() || []
      const menuIds = [...checkedKeys, ...halfCheckedKeys]
      await assignRoleMenus({ roleId: formData.id, menuIds })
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
    await ElMessageBox.confirm('确认删除该角色？删除后数据将标记为已删除，不可恢复。', '提示', { type: 'warning' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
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
