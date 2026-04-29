<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
          <el-button v-if="hasBtnPerm('system:log:delete')" type="danger" @click="handleClear">
            <el-icon><Delete /></el-icon> 清空日志
          </el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="query-form">
        <el-form-item label="日志类型">
          <el-select v-model="queryForm.logType" placeholder="请选择" clearable style="width: 140px">
            <el-option label="登录操作" value="login" />
            <el-option label="业务操作" value="business" />
            <el-option label="系统管理" value="system" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="日志标题">
          <el-input v-model="queryForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe @row-dblclick="handleRowDblclick">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="logType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.logType)">
              {{ typeLabel(row.logType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="requestUrl" label="请求URL" min-width="180" show-overflow-tooltip />
        <el-table-column prop="method" label="方法" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="executeTime" label="耗时(ms)" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.executeTime > 1000 ? '#f56c6c' : '#67c23a' }">
              {{ row.executeTime }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-dropdown v-if="hasBtnPerm('system:log:delete')" trigger="click" @command="(cmd: string) => handleMoreAction(cmd, row)">
              <el-button type="primary" link>
                更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="delete">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="日志详情" width="700px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="日志ID">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="日志类型">{{ typeLabel(detailData.logType) }}</el-descriptions-item>
        <el-descriptions-item label="日志标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ detailData.requestUrl }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detailData.method }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ detailData.ip }}</el-descriptions-item>
        <el-descriptions-item label="执行耗时">{{ detailData.executeTime }} ms</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="请求参数">
          <pre class="json-pre">{{ formatJson(detailData.requestParams) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="响应数据">
          <pre class="json-pre">{{ formatJson(detailData.responseData) }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Search, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getLogList, deleteLog, clearLogs } from '@/api/log'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const detailVisible = ref(false)
const detailData = ref<any>({})

const queryForm = reactive({
  logType: '',
  title: '',
  timeRange: [] as string[],
})

const logTagTypeMap: Record<string, string> = {
  login: 'warning',
  business: '',
  system: 'success',
  other: 'info',
}

const typeMap: Record<string, string> = {
  login: '登录操作', business: '业务操作', system: '系统管理', other: '其他'
}

function typeLabel(type?: string) {
  return typeMap[type || ''] || type || '-'
}

function typeTagType(type?: string) {
  return logTagTypeMap[type || ''] || 'info'
}

function formatJson(str?: string) {
  if (!str) return '-'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

function hasBtnPerm(permission: string) {
  return userStore.hasPermission(permission)
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await getLogList({
      current: currentPage.value,
      size: 10,
      logType: queryForm.logType,
      title: queryForm.title,
      startTime: queryForm.timeRange?.[0],
      endTime: queryForm.timeRange?.[1],
    })
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  currentPage.value = page
  loadData()
}

function handleSearch() {
  currentPage.value = 1
  loadData()
}

function handleReset() {
  queryForm.logType = ''
  queryForm.title = ''
  queryForm.timeRange = []
  currentPage.value = 1
  loadData()
}

function handleDetail(row: any) {
  detailData.value = row
  detailVisible.value = true
}

function handleRowDblclick(row: any) {
  handleDetail(row)
}

async function handleMoreAction(command: string, row: any) {
  if (command === 'delete') {
    await handleDelete(row)
  }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该日志？', '提示', { type: 'warning' })
    await deleteLog(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    if (e?.message && e.message !== 'cancel') {
      ElMessage.error(e.message)
    }
  }
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确认清空所有日志？此操作不可恢复！', '警告', { type: 'error' })
    await clearLogs()
    ElMessage.success('清空成功')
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

  .query-form {
    margin-bottom: 16px;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }

  .json-pre {
    margin: 0;
    padding: 8px;
    background: #f5f7fa;
    border-radius: 4px;
    max-height: 300px;
    overflow: auto;
    white-space: pre-wrap;
    word-break: break-all;
    font-family: monospace;
    font-size: 12px;
  }
}
</style>
