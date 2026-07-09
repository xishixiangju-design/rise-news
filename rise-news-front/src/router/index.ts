import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/HomeView.vue')
  },
  {
    path: '/auth/login',
    name: 'Login',
    component: () => import('../views/auth/LoginView.vue')
  },
  {
    path: '/auth/register',
    name: 'Register',
    component: () => import('../views/auth/RegisterView.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/DashboardView.vue')
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('../views/admin/CategoryView.vue')
      },
      {
        path: 'articles',
        name: 'Articles',
        component: () => import('../views/admin/ArticleListView.vue')
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/admin/UserManageView.vue')
      }
    ]
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/user/ProfileView.vue')
  },
  {
    path: '/profile/article/edit/:id?',
    name: 'ProfileArticleEdit',
    component: () => import('../views/admin/ArticleEditView.vue') // Reusing the same component for now
  },
  {
    path: '/news/:id',
    name: 'NewsDetail',
    component: () => import('../views/news/NewsDetailView.vue')
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('../views/news/SearchResultView.vue')
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// Navigation guard
router.beforeEach(async (to, _from, next) => {
  const token = localStorage.getItem('token');
  
  // Try to load user info if token exists but not in store yet
  // We need to import the store dynamically here to avoid circular dependencies
  const { useAuthStore } = await import('../store/auth');
  const authStore = useAuthStore();
  
  if (token && !authStore.userInfo) {
    await authStore.fetchUserInfo();
  }

  const role = authStore.userInfo?.role;

  if (to.path.startsWith('/admin')) {
    if (!token) {
      next('/auth/login');
    } else if (role !== 'ADMIN') {
      next('/'); // redirect non-admins
    } else {
      next();
    }
  } else if (to.path.startsWith('/profile/article/edit')) {
    if (!token) {
      next('/auth/login');
    } else if (role !== 'AUTHOR' && role !== 'ADMIN') {
      next('/profile'); // redirect non-authors/admins
    } else {
      next();
    }
  } else if (to.path.startsWith('/profile')) {
    if (!token) {
      next('/auth/login');
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;
