import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/pages/login/index.vue'),
      meta: { noAuth: true, title: '登录' },
    },
    {
      path: '/sso/callback',
      name: 'SsoCallback',
      component: () => import('@/pages/sso/callback.vue'),
      meta: { noAuth: true, title: '统一认证中' },
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/layouts/default.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: '/dashboard',
          name: 'Dashboard',
          component: () => import('@/pages/index.vue'),
          meta: { title: '工作台', icon: 'HomeFilled' },
        },
        {
          path: '/system/user',
          name: 'SystemUser',
          component: () => import('@/pages/system/user/index.vue'),
          meta: { title: '用户管理', permission: 'system:user:list' },
        },
        {
          path: '/system/role',
          name: 'SystemRole',
          component: () => import('@/pages/system/role/index.vue'),
          meta: { title: '角色管理', permission: 'system:role:list' },
        },
        {
          path: '/system/menu',
          name: 'SystemMenu',
          component: () => import('@/pages/system/menu/index.vue'),
          meta: { title: '菜单管理', permission: 'system:menu:list' },
        },
        {
          path: '/system/dept',
          name: 'SystemDept',
          component: () => import('@/pages/system/dept/index.vue'),
          meta: { title: '部门管理', permission: 'system:dept:list' },
        },
        {
          path: '/system/log',
          name: 'SystemLog',
          component: () => import('@/pages/system/log/index.vue'),
          meta: { title: '操作日志', permission: 'system:log:list' },
        },
        {
          path: '/base/goods',
          name: 'BaseGoods',
          component: () => import('@/pages/base/goods/index.vue'),
          meta: { title: '货品管理', permission: 'base:goods:list' },
        },
        {
          path: '/base/goods-category',
          name: 'BaseGoodsCategory',
          component: () => import('@/pages/base/goods-category/index.vue'),
          meta: { title: '货品分类', permission: 'base:goods:list' },
        },
        {
          path: '/base/carrier',
          name: 'BaseCarrier',
          component: () => import('@/pages/base/carrier/index.vue'),
          meta: { title: '承运商管理', permission: 'base:carrier:list' }
        },
        {
          path: '/inquiry/sheet',
          name: 'InquirySheet',
          component: () => import('@/pages/inquiry/sheet/index.vue'),
          meta: { title: '询价单', permission: 'inquiry:sheet:list' },
        },
        {
          path: '/inquiry/sheet/create',
          name: 'InquirySheetCreate',
          component: () => import('@/pages/inquiry/sheet/create.vue'),
          meta: { title: '新建询价单', permission: 'inquiry:sheet:list' },
        },
        {
          path: '/inquiry/sheet/detail/:id',
          name: 'InquirySheetDetail',
          component: () => import('@/pages/inquiry/sheet/detail.vue'),
          meta: { title: '询价单详情', permission: 'inquiry:sheet:list' },
        },
        {
          path: '/inquiry/quote/my-list',
          name: 'InquiryQuoteMyList',
          component: () => import('@/pages/inquiry/quote/my-list.vue'),
          meta: { title: '我的询价', permission: 'inquiry:quote:my-sheets' }
        },
        {
          path: '/inquiry/compare/:sheetId',
          name: 'InquiryCompare',
          component: () => import('@/pages/inquiry/compare/index.vue'),
          meta: { title: '比价分析', permission: 'inquiry:compare:view' }
        },
        {
          path: '/inquiry/bid',
          name: 'InquiryBid',
          component: () => import('@/pages/inquiry/bid/index.vue'),
          meta: { title: '中标管理', permission: 'inquiry:bid:detail' }
        },
        {
          path: '/order/manage',
          name: 'OrderManage',
          component: () => import('@/pages/order/manage/index.vue'),
          meta: { title: '订单管理', permission: 'order:manage:list' },
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      redirect: '/dashboard',
      meta: { noAuth: true },
    },
  ],
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  // 不需要登录的页面直接放行
  if (to.meta.noAuth) {
    next()
    return
  }

  // 未登录跳登录页
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }

  // 已登录但未加载用户信息，先加载
  if (!userStore.userInfo) {
    try {
      await userStore.loadUserInfo()
      await userStore.loadMenus()
    } catch (e) {
      userStore.logout()
      ElMessage.error('登录已过期，请重新登录')
      next('/login')
      return
    }
  }

  next()
})

export default router
