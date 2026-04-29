<template>
  <div class="dashboard">
    <!-- 顶部工具栏 -->
    <div class="dashboard-toolbar">
      <div class="welcome-text">
        <h2>欢迎回来，{{ userStore.userInfo?.realName || '管理员' }}</h2>
        <p>今天是 {{ today }}，祝您工作愉快</p>
      </div>
      <div class="toolbar-actions">
        <el-input
          v-model="searchQuery"
          placeholder="搜索功能、菜单..."
          class="search-input"
          :prefix-icon="Search"
          clearable
        />
        <el-badge :value="3" class="toolbar-icon">
          <el-button circle :icon="Bell" @click="handleNotification" />
        </el-badge>
        <el-badge :value="1" class="toolbar-icon" type="success">
          <el-button circle :icon="Message" @click="handleMessage" />
        </el-badge>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in statsList" :key="stat.label">
        <div class="stat-card">
          <div class="stat-card-inner">
            <div class="stat-icon-wrapper" :style="{ background: stat.bgColor }">
              <el-icon :size="22" color="#fff"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
          <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
            <el-icon size="12"><ArrowUp v-if="stat.trend > 0" /><ArrowDown v-else /></el-icon>
            <span>{{ Math.abs(stat.trend) }}%</span>
            <span class="trend-text">较上月</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="16" class="section-row">
      <el-col :span="24">
        <div class="section-card">
          <div class="section-header">
            <h3>快捷操作</h3>
          </div>
          <div class="quick-grid">
            <div
              v-for="action in quickActions"
              :key="action.label"
              class="quick-item"
              @click="$router.push(action.path)"
            >
              <div class="quick-icon" :style="{ background: action.bgColor }">
                <el-icon :size="20" color="#fff"><component :is="action.icon" /></el-icon>
              </div>
              <span class="quick-label">{{ action.label }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 中下部分：最近动态 + 待办/公告 -->
    <el-row :gutter="16" class="section-row">
      <el-col :xs="24" :md="14">
        <div class="section-card">
          <div class="section-header">
            <h3>最近动态</h3>
            <el-link type="primary" :underline="false" @click="$router.push('/inquiry/sheet')">查看全部</el-link>
          </div>
          <div class="activity-list">
            <div v-for="(item, index) in activities" :key="index" class="activity-item">
              <div class="activity-dot" :style="{ background: item.color }"></div>
              <div class="activity-content">
                <div class="activity-title">{{ item.title }}</div>
                <div class="activity-desc">{{ item.desc }}</div>
                <div class="activity-time">{{ item.time }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :md="10">
        <div class="section-card">
          <div class="section-header">
            <h3>待办事项</h3>
            <el-tag size="small" type="warning">{{ todos.filter(t => !t.done).length }} 待处理</el-tag>
          </div>
          <div class="todo-list">
            <div
              v-for="(todo, index) in todos"
              :key="index"
              class="todo-item"
              :class="{ done: todo.done }"
              @click="toggleTodo(index)"
            >
              <el-icon :size="16" class="todo-check">
                <CircleCheck v-if="todo.done" />
                <CircleCheckFilled v-else />
              </el-icon>
              <span class="todo-text">{{ todo.text }}</span>
              <el-tag size="small" :type="todo.priority === 'high' ? 'danger' : todo.priority === 'medium' ? 'warning' : 'info'">
                {{ todo.priorityText }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="section-card" style="margin-top: 16px;">
          <div class="section-header">
            <h3>系统公告</h3>
          </div>
          <div class="notice-list">
            <div v-for="(notice, index) in notices" :key="index" class="notice-item">
              <el-tag size="small" :type="notice.type" effect="plain">{{ notice.tag }}</el-tag>
              <span class="notice-text">{{ notice.text }}</span>
              <span class="notice-date">{{ notice.date }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  Search, Bell, Message, Document, CircleCheck, Timer, User,
  ArrowUp, ArrowDown, Plus, Setting, Goods, PriceTag, Van, List,
  CircleCheckFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const searchQuery = ref('')

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

const statsList = [
  { label: '询价单总数', value: '128', icon: Document, bgColor: '#3b82f6', trend: 12 },
  { label: '已完成询价', value: '86', icon: CircleCheck, bgColor: '#10b981', trend: 8 },
  { label: '进行中询价', value: '32', icon: Timer, bgColor: '#f59e0b', trend: -3 },
  { label: '供应商数量', value: '45', icon: User, bgColor: '#ef4444', trend: 5 },
]

const quickActions = [
  { label: '新建询价单', icon: Plus, path: '/inquiry/sheet/create', bgColor: '#3b82f6' },
  { label: '货品管理', icon: Goods, path: '/base/goods', bgColor: '#8b5cf6' },
  { label: '承运商管理', icon: Van, path: '/base/carrier', bgColor: '#10b981' },
  { label: '比价分析', icon: PriceTag, path: '/inquiry/compare/1', bgColor: '#f59e0b' },
  { label: '订单管理', icon: List, path: '/order/manage', bgColor: '#ec4899' },
  { label: '用户管理', icon: User, path: '/system/user', bgColor: '#06b6d4' },
]

const activities = [
  {
    title: '新建询价单 #INQ-2026-0042',
    desc: '钢材采购询价，包含3家供应商',
    time: '10分钟前',
    color: '#3b82f6'
  },
  {
    title: '供应商 "华东物流" 提交报价',
    desc: '询价单 #INQ-2026-0040 收到新报价',
    time: '1小时前',
    color: '#10b981'
  },
  {
    title: '询价单 #INQ-2026-0038 完成比价',
    desc: '已选择最优供应商并生成订单',
    time: '3小时前',
    color: '#8b5cf6'
  },
  {
    title: '系统更新通知',
    desc: 'v1.1.0 版本已发布，新增导出功能',
    time: '昨天',
    color: '#f59e0b'
  },
]

const todos = ref([
  { text: '审核询价单 #INQ-2026-0041', done: false, priority: 'high', priorityText: '紧急' },
  { text: '补充供应商资质材料', done: false, priority: 'medium', priorityText: '中等' },
  { text: '确认本周采购计划', done: true, priority: 'low', priorityText: '一般' },
  { text: '更新货品价格信息', done: false, priority: 'medium', priorityText: '中等' },
])

const notices = [
  { tag: '功能', text: '询价单支持批量导出Excel', date: '04-27', type: 'primary' },
  { tag: '维护', text: '系统将于本周日凌晨进行维护', date: '04-26', type: 'warning' },
  { tag: '通知', text: '新增承运商管理模块', date: '04-25', type: 'success' },
]

function toggleTodo(index: number) {
  todos.value[index].done = !todos.value[index].done
}

function handleNotification() {
  // 可以扩展为打开通知抽屉
}

function handleMessage() {
  // 可以扩展为打开消息抽屉
}
</script>

<style scoped lang="scss">
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

/* 顶部工具栏 */
.dashboard-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;

  .welcome-text {
    h2 {
      margin: 0 0 4px;
      font-size: 22px;
      font-weight: 600;
      color: #1f2937;
    }
    p {
      margin: 0;
      font-size: 14px;
      color: #9ca3af;
    }
  }

  .toolbar-actions {
    display: flex;
    align-items: center;
    gap: 12px;

    .search-input {
      width: 260px;
    }

    .toolbar-icon {
      :deep(.el-button) {
        border: 1px solid #e5e7eb;
        background: #fff;
        color: #6b7280;
      }
    }
  }
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 16px;

  .stat-card {
    background: #fff;
    border: 1px solid #e5e7eb;
    border-radius: 12px;
    padding: 20px;
    transition: box-shadow 0.2s;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
    }

    .stat-card-inner {
      display: flex;
      align-items: center;
      gap: 14px;
      margin-bottom: 12px;
    }

    .stat-icon-wrapper {
      width: 44px;
      height: 44px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    .stat-content {
      .stat-value {
        font-size: 24px;
        font-weight: 700;
        color: #1f2937;
        line-height: 1.2;
      }
      .stat-label {
        font-size: 13px;
        color: #9ca3af;
        margin-top: 2px;
      }
    }

    .stat-trend {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      font-weight: 500;

      &.up {
        color: #10b981;
      }
      &.down {
        color: #ef4444;
      }

      .trend-text {
        color: #9ca3af;
        font-weight: 400;
        margin-left: 2px;
      }
    }
  }
}

/* 通用区块卡片 */
.section-row {
  margin-bottom: 16px;
}

.section-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;

    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1f2937;
    }
  }
}

/* 快捷操作 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 16px;

  .quick-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 16px 8px;
    border-radius: 10px;
    cursor: pointer;
    transition: background 0.2s;

    &:hover {
      background: #f9fafb;
    }

    .quick-icon {
      width: 44px;
      height: 44px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .quick-label {
      font-size: 13px;
      color: #4b5563;
    }
  }
}

/* 最近动态 */
.activity-list {
  .activity-item {
    display: flex;
    gap: 12px;
    padding: 14px 0;
    border-bottom: 1px solid #f3f4f6;

    &:last-child {
      border-bottom: none;
    }

    .activity-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      margin-top: 6px;
      flex-shrink: 0;
    }

    .activity-content {
      flex: 1;

      .activity-title {
        font-size: 14px;
        font-weight: 500;
        color: #1f2937;
      }
      .activity-desc {
        font-size: 13px;
        color: #9ca3af;
        margin-top: 2px;
      }
      .activity-time {
        font-size: 12px;
        color: #d1d5db;
        margin-top: 4px;
      }
    }
  }
}

/* 待办事项 */
.todo-list {
  .todo-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 0;
    border-bottom: 1px solid #f3f4f6;
    cursor: pointer;
    transition: opacity 0.2s;

    &:last-child {
      border-bottom: none;
    }

    &.done {
      opacity: 0.5;

      .todo-text {
        text-decoration: line-through;
        color: #9ca3af;
      }
    }

    .todo-check {
      color: #d1d5db;
      flex-shrink: 0;
    }

    &.done .todo-check {
      color: #10b981;
    }

    .todo-text {
      flex: 1;
      font-size: 14px;
      color: #374151;
    }
  }
}

/* 公告 */
.notice-list {
  .notice-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 0;
    border-bottom: 1px solid #f3f4f6;

    &:last-child {
      border-bottom: none;
    }

    .notice-text {
      flex: 1;
      font-size: 13px;
      color: #4b5563;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .notice-date {
      font-size: 12px;
      color: #d1d5db;
      flex-shrink: 0;
    }
  }
}

@media (max-width: 768px) {
  .dashboard-toolbar {
    .toolbar-actions {
      width: 100%;
      .search-input {
        flex: 1;
        width: auto;
      }
    }
  }
}
</style>
