import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/workflow' },
    {
      path: '/services',
      name: 'services',
      component: () => import('@/views/ServiceRegistryView.vue'),
    },
    {
      path: '/workflow',
      name: 'workflow',
      component: () => import('@/views/WorkflowView.vue'),
    },
    {
      path: '/tools',
      name: 'tools',
      component: () => import('@/views/ToolAuthView.vue'),
    },
  ],
})

export default router
