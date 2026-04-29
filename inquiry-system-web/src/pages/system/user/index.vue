<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button v-if="hasBtnPerm('system:user:create')" type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon> 新增用户
          </el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="query-form">
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="用户名/姓名/手机号" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="queryForm.keyword = ''; loadData()">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        @row-dblclick="handleRowDblclick"
        :row-class-name="rowClassName"
      >
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column label="部门">
          <template #default="{ row }">
            {{ getDeptName(row.deptId) }}
          </template>
        </el-table-column>
        <el-table-column prop="roleNames" label="角色" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" :effect="row.isDeleted === 1 ? 'plain' : 'light'">
              {{ row.status === 1 ? '有效' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.isDeleted === 0">
              <el-button
                v-if="hasBtnPerm('system:user:update')"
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
                    <el-dropdown-item command="toggleStatus"
                      :disabled="isAdmin(row)"
                    >
                      {{ row.status === 1 ? '停用' : '启用' }}
                    </el-dropdown-item>
                    <el-dropdown-item
                      v-if="hasBtnPerm('system:user:delete')"
                      command="delete"
                      :disabled="isAdmin(row)"
                      divided
                    >删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <el-button
              v-if="hasBtnPerm('system:user:update')"
              type="success"
              link
              @click="handleRecover(row)"
            >恢复</el-button>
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
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 用户详情/新增/编辑弹窗 -->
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
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="dialogMode === 'edit'" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogMode === 'create'">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-tree-select
            v-model="formData.deptId"
            :data="deptList"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            placeholder="请选择部门"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select
            v-model="formData.roleIds"
            multiple
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">有效</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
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
import { getUserList, deleteUser, toggleUserStatus, createUser, updateUser, getUserDetail, recoverUser } from '@/api/user'
import { getDeptList } from '@/api/dept'
import { getRoleList } from '@/api/role'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)

const queryForm = reactive({ keyword: '' })

// 部门/角色数据
const deptList = ref<any[]>([])
const roleList = ref<any[]>([])

// 弹窗相关
const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit' | 'view'>('create')
const dialogTitle = ref('新增用户')
const formRef = ref<any>(null)
const formData = reactive<any>({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  deptId: undefined,
  roleIds: [],
  status: 1,
})

const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await getUserList({ current: currentPage.value, size: 10, keyword: queryForm.keyword })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function loadDeptAndRole() {
  try {
    const [deptRes, roleRes]: any = await Promise.all([getDeptList(), getRoleList()])
    deptList.value = deptRes || []
    roleList.value = (roleRes || []).filter((r: any) => r.isDeleted === 0)
  } catch (e) {
    // ignore
  }
}

function getDeptName(deptId?: number) {
  if (!deptId || !deptList.value.length) return ''
  const find = (list: any[]): string => {
    for (const item of list) {
      if (item.id === deptId) return item.deptName
      if (item.children) {
        const name = find(item.children)
        if (name) return name
      }
    }
    return ''
  }
  return find(deptList.value)
}

function handlePageChange(page: number) {
  currentPage.value = page
  loadData()
}

function isAdmin(row: any) {
  return row.username === 'admin'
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
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.phone = ''
  formData.email = ''
  formData.deptId = undefined
  formData.roleIds = []
  formData.status = 1
}

function handleCreate() {
  dialogMode.value = 'create'
  dialogTitle.value = '新增用户'
  resetForm()
  dialogVisible.value = true
}

async function handleView(row: any) {
  dialogMode.value = 'view'
  dialogTitle.value = '用户详情'
  const detail = await getUserDetail(row.id)
  Object.assign(formData, detail)
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  if (!hasBtnPerm('system:user:update')) {
    // 无编辑权限，只能查看
    await handleView(row)
    return
  }
  dialogMode.value = 'edit'
  dialogTitle.value = '编辑用户'
  const detail = await getUserDetail(row.id)
  Object.assign(formData, detail)
  dialogVisible.value = true
}

function handleRowDblclick(row: any) {
  // 有编辑权限则打开编辑，否则只读查看
  if (hasBtnPerm('system:user:update') && row.isDeleted === 0) {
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
      await createUser({ ...formData })
      ElMessage.success('新增成功')
    } else {
      await updateUser({ ...formData })
      ElMessage.success('编辑成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  }
}

async function handleToggleStatus(row: any) {
  try {
    const action = row.status === 1 ? '停用' : '启用'
    await ElMessageBox.confirm(`确认${action}该用户？`, '提示', { type: 'warning' })
    await toggleUserStatus(row.id)
    ElMessage.success(`${action}成功`)
    loadData()
  } catch (e) {
    // cancel
  }
}

async function handleMoreAction(command: string, row: any) {
  switch (command) {
    case 'view':
      handleView(row)
      break
    case 'toggleStatus':
      await handleToggleStatus(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该用户？删除后数据将标记为已删除，不可恢复。', '提示', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleRecover(row: any) {
  try {
    await ElMessageBox.confirm('确认恢复该用户？恢复后数据将恢复正常状态。', '提示', { type: 'warning' })
    await recoverUser(row.id)
    ElMessage.success('恢复成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

onMounted(() => {
  loadData()
  loadDeptAndRole()
})
</script>

<style scoped lang="scss">
.page-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .query-form {
    margin-bottom: 16px;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>

<style lang="scss">
// 已删除数据行灰色标记（全局样式，不受scoped限制）
.el-table .deleted-row {
  background-color: #f5f7fa !important;
  color: #909399 !important;

  td {
    background-color: #f5f7fa !important;
  }
}
</style>
