<template>
  <div class="portal-wrapper">
    <!-- 与前台一致的头部 -->
    <AppHeader />
    
    <!-- 类似前台的红线导航栏 -->
    <nav class="nav-bar admin-nav">
      <div class="container">
        <ul class="nav-list flex">
          <li>
            <router-link to="/admin" class="nav-item">管理后台中心</router-link>
          </li>
        </ul>
      </div>
    </nav>

    <!-- 主体区域 -->
    <main class="container admin-main flex justify-between">
      <!-- 左侧菜单 (轻量级风格) -->
      <aside class="admin-sidebar">
        <div class="sidebar-title">管理菜单</div>
        <ul class="sidebar-menu">
          <li v-for="item in navItems" :key="item.path">
             <router-link :to="item.path" class="menu-link" active-class="active">{{ item.name }}</router-link>
          </li>
        </ul>
      </aside>
      
      <!-- 右侧内容区 (Element Plus 表格/卡片) -->
      <div class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
    
    <!-- 与前台一致的页脚 -->
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'

const navItems = [
  { path: '/admin/dashboard', name: '仪表盘' },
  { path: '/admin/articles', name: '文章管理' },
  { path: '/admin/categories', name: '分类管理' },
  { path: '/admin/users', name: '用户管理' }
]
</script>

<style scoped>
.portal-wrapper {
  background-color: #f5f6f6;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 导航栏样式 (复用 NavBar 风格) */
.nav-bar {
  background-color: #fff;
  border-bottom: 2px solid #ff0033;
}

.nav-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  display: block;
  padding: 12px 20px;
  color: #333;
  font-weight: bold;
  font-size: 15px;
  text-decoration: none;
  border-bottom: 3px solid transparent;
}

.nav-item.router-link-active {
  color: #ff0033;
  border-bottom-color: #ff0033;
}

.admin-main {
  margin-top: 20px;
  margin-bottom: 40px;
  flex: 1;
}

.admin-sidebar {
  width: 200px;
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 15px 0;
  height: fit-content;
}

.sidebar-title {
  font-weight: bold;
  font-size: 14px;
  color: #333;
  padding: 0 15px 10px;
  border-bottom: 1px dotted #ccc;
  margin-bottom: 10px;
}

.sidebar-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu-link {
  display: block;
  padding: 8px 15px;
  color: #0044cc;
  font-size: 13px;
  text-decoration: none;
}

.menu-link:hover {
  text-decoration: underline;
  background-color: #f5f6f6;
}

.menu-link.active {
  color: #333;
  font-weight: bold;
  text-decoration: none;
  background-color: #e6e6e6;
  border-left: 3px solid #ff0033;
}

.admin-content {
  width: 780px;
}

/* 路由切换动画 */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.2s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(10px);
}
</style>
