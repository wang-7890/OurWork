import { createRouter, createWebHistory } from 'vue-router'
import { TOKEN_KEY } from '../api/request'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    redirect: '/square'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: {
      public: true,
      fullscreen: true,
      title: '登录'
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: {
      public: true,
      fullscreen: true,
      title: '注册'
    }
  },
  {
    path: '/square',
    name: 'Square',
    component: () => import('../views/Square.vue'),
    meta: {
      public: true,
      title: '合约广场'
    }
  },
  {
    path: '/contract/create',
    name: 'ContractCreate',
    component: () => import('../views/ContractCreate.vue'),
    meta: {
      title: '发起契约'
    }
  },
  {
    path: '/contract/:id',
    name: 'ContractDetail',
    component: () => import('../views/ContractDetail.vue'),
    meta: {
      title: '合约详情'
    }
  },
  {
    path: '/witness/accept/:code',
    name: 'WitnessAccept',
    component: () => import('../views/WitnessAccept.vue'),
    meta: {
      title: '接受见证邀请'
    }
  },
  {
    path: '/voting',
    name: 'Voting',
    component: () => import('../views/Voting.vue'),
    meta: {
      title: '待裁决'
    }
  },
  {
    path: '/my-verdicts',
    name: 'MyVerdicts',
    component: () => import('../views/MyVerdicts.vue'),
    meta: {
      title: '我的裁决记录'
    }
  },
  {
    path: '/admin/verdicts',
    name: 'AdminVerdict',
    component: () => import('../views/AdminVerdict.vue'),
    meta: {
      title: '兜底裁决',
      requiresAdmin: true
    }
  },
  {
    path: '/admin/disputes',
    name: 'AdminDisputes',
    component: () => import('../views/AdminDisputes.vue'),
    meta: {
      title: '争议仲裁',
      requiresAdmin: true
    }
  },
  {
    path: '/admin/content-audit',
    name: 'AdminContentAudit',
    component: () => import('../views/AdminContentAudit.vue'),
    meta: {
      title: '内容审核',
      requiresAdmin: true
    }
  },
  {
    path: '/admin/fake-proof',
    name: 'AdminFakeProof',
    component: () => import('../views/AdminFakeProof.vue'),
    meta: {
      title: '虚假履约核查',
      requiresAdmin: true
    }
  },
  {
    path: '/admin/users',
    name: 'AdminUsers',
    component: () => import('../views/AdminUsers.vue'),
    meta: {
      title: '用户管理',
      requiresAdmin: true
    }
  },
  {
    path: '/admin/announcements',
    name: 'AdminAnnouncements',
    component: () => import('../views/AdminAnnouncements.vue'),
    meta: {
      title: '平台公告',
      requiresAdmin: true
    }
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/Notifications.vue'),
    meta: {
      title: '通知中心'
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: {
      title: '个人中心'
    }
  },
  {
    path: '/demo/control',
    name: 'DemoControl',
    component: () => import('../views/DemoControl.vue'),
    meta: {
      title: '演示控制',
      // 仅 Mock 演示环境开放，联调真实后端时访问会被守卫拦回广场
      mockOnly: true
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/square',
    meta: {
      public: true
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  if (to.meta?.title) {
    document.title = `${to.meta.title} - 微承诺契约平台`
  } else {
    document.title = '微承诺契约平台'
  }

  if (to.meta?.public) {
    return true
  }

  // 演示控制页只在 Mock 模式下可用，对应后端 demo.enabled 开关
  if (to.meta?.mockOnly && import.meta.env.VITE_USE_MOCK !== 'true') {
    return { path: '/square' }
  }

  const token = localStorage.getItem(TOKEN_KEY)

  if (!token) {
    return {
      path: '/login',
      query: {
        redirect: to.fullPath
      }
    }
  }

  // 管理员页面：前端角色拦截（后端 @SaCheckRole 仍兜底）
  if (to.meta?.requiresAdmin) {
    const authStore = useAuthStore()
    if (!authStore.profile) {
      try {
        await authStore.fetchProfile()
      } catch {
        return { path: '/square' }
      }
    }
    if (authStore.profile?.role !== 'ADMIN') {
      return { path: '/square' }
    }
  }

  return true
})

export default router