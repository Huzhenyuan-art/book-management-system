import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('../views/categories/index.vue'),
        meta: { title: '分类管理', icon: 'Folder', role: 'ADMIN' }
      },
      {
        path: 'books',
        name: 'Books',
        component: () => import('../views/books/index.vue'),
        meta: { title: '图书管理', icon: 'Notebook' }
      },
      {
        path: 'books/:id',
        name: 'BookDetail',
        component: () => import('../views/books/detail.vue'),
        meta: { title: '图书详情', icon: 'Notebook', hidden: true }
      },
      {
        path: 'borrow',
        name: 'Borrow',
        component: () => import('../views/borrow/index.vue'),
        meta: { title: '借阅管理', icon: 'List' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('../views/reservation/index.vue'),
        meta: { title: '预约管理', icon: 'Tickets' }
      },
      {
        path: 'reviews',
        name: 'Reviews',
        component: () => import('../views/reviews/index.vue'),
        meta: { title: '图书评论', icon: 'ChatDotRound' }
      },
      {
        path: 'stats',
        name: 'Stats',
        component: () => import('../views/stats/index.vue'),
        meta: { title: '借阅统计', icon: 'DataAnalysis' }
      },
      {
        path: 'category-stats',
        name: 'CategoryStats',
        component: () => import('../views/category-stats/index.vue'),
        meta: { title: '分类统计', icon: 'PieChart' }
      },
      {
        path: 'borrow-rank',
        name: 'BorrowRank',
        component: () => import('../views/borrow-rank/index.vue'),
        meta: { title: '借阅排行', icon: 'Trophy' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/users/index.vue'),
        meta: { title: '用户管理', icon: 'User', role: 'ADMIN' }
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('../views/roles/index.vue'),
        meta: { title: '角色管理', icon: 'Lock', role: 'ADMIN' }
      },
      {
        path: 'permissions',
        name: 'Permissions',
        component: () => import('../views/permissions/index.vue'),
        meta: { title: '权限管理', icon: 'Key', role: 'ADMIN' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('../views/notifications/index.vue'),
        meta: { title: '我的消息', icon: 'Bell' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/announcements/index.vue'),
        meta: { title: '公告管理', icon: 'Promotion', role: 'ADMIN' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      const role = localStorage.getItem('role')
      if (to.meta.role && to.meta.role !== role) {
        next('/')
      } else {
        next()
      }
    } else {
      next('/login')
    }
  }
})

export default router
