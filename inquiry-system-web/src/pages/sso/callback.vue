<template>
  <div class="sso-callback">
    <el-result icon="info" title="正在处理登录..." sub-title="请稍候，正在完成统一认证">
      <template #extra>
        <el-spinner />
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  const token = route.query.token as string
  if (token) {
    // 将门户返回的 token 写入本地
    userStore.token = token
    localStorage.setItem('token', token)
    try {
      await userStore.loadUserInfo()
      await userStore.loadMenus()
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } catch (e: any) {
      ElMessage.error(e.message || '登录信息加载失败')
      userStore.logout()
      router.push('/login')
    }
  } else {
    ElMessage.error('登录回调缺少 token')
    router.push('/login')
  }
})
</script>

<style scoped>
.sso-callback {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
