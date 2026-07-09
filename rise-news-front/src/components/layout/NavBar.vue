<template>
  <nav class="nav-bar">
    <div class="container">
      <ul class="nav-list flex">
        <li v-for="item in navItems" :key="item.id || item.key">
          <a href="#" class="nav-item" :class="{ active: isActive(item) }" @click.prevent="handleNavClick(item)">
            {{ item.name || t(`nav.${item.key}`) }}
          </a>
        </li>
      </ul>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import request from '../../utils/request'

/**
 * NavBarコンポーネント
 * - メインナビゲーションリンクを表示する（動的カテゴリ）
 */

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// カテゴリリスト（固定のトップ + 動的カテゴリ）
const navItems = ref<any[]>([
  { key: 'top', name: t('nav.top') }
])

const fetchCategories = async () => {
  try {
    const data: any = await request.get('/categories/list')
    if (data && Array.isArray(data)) {
      // 動的カテゴリを追加
      navItems.value = [
        { key: 'top', name: t('nav.top') },
        ...data
      ]
    }
  } catch (error) {
    console.error('Failed to fetch categories', error)
  }
}

const isActive = (item: any) => {
  if (item.key === 'top') {
    return !route.query.category
  }
  return Number(route.query.category) === item.id
}

const handleNavClick = (item: any) => {
  if (item.key === 'top') {
    router.push({ path: '/' })
  } else {
    router.push({ path: '/', query: { category: item.id } })
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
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

.nav-item:hover {
  color: #ff0033;
  text-decoration: none;
}

.nav-item.active {
  color: #ff0033;
  border-bottom-color: #ff0033;
}
</style>
