import { defineStore } from 'pinia'
import { getRouters } from '@/api/auth'
import Layout from '@/layout/index.vue'

const modules = import.meta.glob('../views/**/*.vue')

export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/index.vue'),
    hidden: true
  },
  {
    path: '/404',
    component: () => import('@/views/error/404.vue'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled', affix: true }
      }
    ]
  }
]

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    routes: [],
    addRoutes: []
  }),
  actions: {
    async generateRoutes() {
      const res = await getRouters()
      const asyncRoutes = filterAsyncRoutes(res.data)
      this.addRoutes = asyncRoutes
      this.routes = constantRoutes.concat(asyncRoutes)
      return asyncRoutes
    }
  }
})

function filterAsyncRoutes(routes) {
  const res = []
  routes.forEach(route => {
    const tmp = { ...route }
    if (tmp.component === 'Layout') {
      tmp.component = Layout
    } else if (tmp.component) {
      const component = tmp.component
      tmp.component = modules[`../views/${component}.vue`]
    }
    if (tmp.children) {
      tmp.children = filterAsyncRoutes(tmp.children)
    }
    res.push(tmp)
  })
  return res
}
