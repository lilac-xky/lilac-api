import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import BasicLayout from '../layouts/BasicLayout.vue'
import Home from '../views/Home.vue'
import Login from '../views/login/Login.vue'
import Register from '../views/login/Register.vue'
import UserManagement from '../views/user/UserManagement.vue'
import InterfaceManagement from '../views/interface/InterfaceManagement.vue'
import InterfaceMarket from '../views/market/InterfaceMarket.vue'
import InterfaceDetail from '../views/market/InterfaceDetail.vue'
import ApiKeyManage from '../views/user/ApiKeyManage.vue'
import UserInterfaceInfoManagement from '../views/userInterfaceInfo/UserInterfaceInfoManagement.vue'
import MyInterfaceUsage from '../views/user/MyInterfaceUsage.vue'
import { useUserStore } from '@/stores/user'
import { currentUser } from '@/api/adminController'

type LoginRole = 'admin' | 'user';

declare module 'vue-router' {
  interface RouteMeta {
    public?: boolean;
    allowRoles?: LoginRole[];
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { public: true },
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: { public: true },
  },
  {
    path: '/',
    component: BasicLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: Home,
        meta: { allowRoles: ['admin'] },
      },
      {
        path: 'user/manage',
        name: 'userManage',
        component: UserManagement,
        meta: { allowRoles: ['admin'] },
      },
      {
        path: 'interface/manage',
        name: 'interfaceManage',
        component: InterfaceManagement,
        meta: { allowRoles: ['admin'] },
      },
      {
        path: 'market',
        name: 'market',
        component: InterfaceMarket,
        meta: { allowRoles: ['admin', 'user'] },
      },
      {
        path: 'market/:id',
        name: 'marketDetail',
        component: InterfaceDetail,
        meta: { allowRoles: ['admin', 'user'] },
      },
      {
        path: 'user/apikey',
        name: 'apiKeyManage',
        component: ApiKeyManage,
        meta: { allowRoles: ['user'] },
      },
      {
        path: 'userInterfaceInfo/manage',
        name: 'userInterfaceInfoManage',
        component: UserInterfaceInfoManagement,
        meta: { allowRoles: ['admin'] },
      },
      {
        path: 'user/interface-usage',
        name: 'myInterfaceUsage',
        component: MyInterfaceUsage,
        meta: { allowRoles: ['user'] },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

// 每种身份的默认落地页
const HOME_BY_ROLE: Record<LoginRole, string> = {
  admin: '/',
  user: '/market',
};

let adminTokenVerified = false;

// 全局前置守卫：登录态 + 角色访问校验
router.beforeEach(async (to) => {
  if (to.meta?.public) return true;
  const { loginUser, loginType, clearLoginUser } = useUserStore();
  if (!loginUser?.token || !loginType) {
    return { path: '/login', query: { redirect: to.fullPath } };
  }

  // admin 身份首次导航时向后端验证 token 有效性
  if (loginType === 'admin' && !adminTokenVerified) {
    adminTokenVerified = true;
    try {
      await currentUser({ silentError: true });
    } catch {
      clearLoginUser();
      return { path: '/login', query: { redirect: to.fullPath } };
    }
  }

  const allow = to.meta?.allowRoles;
  if (allow && !allow.includes(loginType)) {
    // 当前身份无权访问该页面 → 跳到对应身份的默认首页
    return { path: HOME_BY_ROLE[loginType] };
  }
  return true;
});

export default router
