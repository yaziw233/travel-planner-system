
import { createRouter, createWebHistory } from 'vue-router'

const HomeView = () => import('../views/HomeView.vue')
const MainLayout = () => import('../layouts/MainLayout.vue')

const DashboardView = () => import('../views/DashboardView.vue')
const TripsView = () => import('../views/TripsView.vue')
const TripCreateView = () => import('../views/TripCreateView.vue')
const TripDetailView = () => import('../views/TripDetailView.vue')
const DestinationDetailView = () => import('../views/DestinationDetailView.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),

  routes: [
    {
      path: '/join',
      name: 'trip-invite',
      component: () => import('../views/TripInviteView.vue'),
      meta: { title: '加入旅行' }
    },
    {
      path: '/share/:token',
      alias: '/shares/:token',
      name: 'shared-trip',
      component: () => import('../views/sharing/SharedTripView.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/account/AuthView.vue'),
      props: { mode: 'login' }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/account/AuthView.vue'),
      props: { mode: 'register' }
    },

    // 游客首页
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/destinations/:slug',
      name: 'destination-detail',
      component: DestinationDetailView
    },

    // 用户及管理员系统
    {
      path: '/app',
      component: MainLayout,

      children: [
        {
          path: 'itinerary/:id?',
          name: 'itinerary',
          component: () => import('../views/itinerary/ItineraryView.vue'),
          meta: { title: '每日行程' }
        },

        ...[
          { path: 'pois', name: 'pois', title: '景点发现' },
          { path: 'favorites', name: 'favorites', title: '我的收藏' },
          { path: 'pois/:poiId(\\d+)', name: 'poi-detail', title: '景点详情' }
        ].map(({ path, name, title }) => ({
          path,
          name,
          meta: { title },
          component: () => import('../views/pois/PoiView.vue')
        })),

        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/account/ProfileView.vue'),
          meta: { title: '个人信息' }
        },

        // 管理员：用户管理
        {
          path: 'admin/users',
          name: 'admin-users',
          component: () => import('../views/admin/AdminUsersView.vue'),
          meta: {
            title: '用户管理',
            requiresAdmin: true
          }
        },

        // 管理员：景点管理
        {
          path: 'admin/pois',
          name: 'admin-pois',
          component: () => import('../views/admin/AdminPoisView.vue'),
          meta: {
            title: '景点管理',
            requiresAdmin: true
          }
        },

        // 管理员：系统权限设置
        {
          path: 'admin/system-settings',
          name: 'admin-system-settings',
          component: () => import('../views/admin/AdminSystemSettingsView.vue'),
          meta: {
            title: '系统权限设置',
            requiresAdmin: true
          }
        },

        // 管理员：操作日志
        {
          path: 'admin/operation-logs',
          name: 'admin-operation-logs',
          component: () => import('../views/admin/OperationLogsView.vue'),
          meta: {
            title: '操作日志',
            requiresAdmin: true
          }
        },

        {
          path: '',
          redirect: '/app/dashboard'
        },
        {
          path: 'dashboard',
          name: 'dashboard',
          component: DashboardView,
          meta: { title: '工作台' }
        },
        {
          path: 'trips',
          name: 'trips',
          component: TripsView,
          meta: { title: '我的旅行' }
        },
        {
          path: 'trips/create',
          name: 'trip-create',
          component: TripCreateView,
          meta: { title: '创建旅行' }
        },
        {
          path: 'trips/:id/members',
          name: 'trip-members',
          component: () => import('../views/TripMembersView.vue'),
          meta: { title: '成员管理' }
        },
        {
          path: 'trips/:id/expenses',
          name: 'trip-expenses',
          component: () => import('../views/expenses/ExpenseManagementView.vue'),
          meta: { title: '费用管理' }
        },
        {
          path: 'trips/:id',
          name: 'trip-detail',
          component: TripDetailView,
          meta: { title: '旅行详情' }
        }
      ]
    },

    // 兼容原来的页面地址
    {
      path: '/dashboard',
      redirect: '/app/dashboard'
    },
    {
      path: '/trips',
      redirect: '/app/trips'
    },
    {
      path: '/trips/create',
      redirect: '/app/trips/create'
    },
    {
      path: '/trips/:id',
      redirect: to => `/app/trips/${to.params.id}`
    },

    // 未知地址返回首页
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

export default router
