<template>
  <header class="app-header">
    <div class="container flex items-center justify-between header-inner">
      <!-- ロゴ部分 -->
      <div class="logo">
        <router-link to="/">
          <span class="logo-text">rise-news</span>
        </router-link>
      </div>

      <!-- 検索ボックス -->
      <div class="search-box">
        <div class="search-tabs">
          <a href="#" class="active">{{ t('searchTabs.web') }}</a>
          <a href="#">{{ t('searchTabs.image') }}</a>
          <a href="#">{{ t('searchTabs.video') }}</a>
          <a href="#">{{ t('searchTabs.chiebukuro') }}</a>
          <a href="#">{{ t('searchTabs.map') }}</a>
          <a href="#">{{ t('searchTabs.realtime') }}</a>
        </div>
        <el-input
          v-model="searchQuery"
          :placeholder="t('header.searchPlaceholder')"
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <!-- 右側のアクションエリア (言語切替・ログイン) -->
      <div class="actions flex items-center">
        <!-- 言語切り替え (ドロップダウン) -->
        <el-dropdown trigger="click" @command="handleLangChange" style="margin-right: 15px;">
          <span class="el-dropdown-link lang-btn">
            {{ currentLangLabel }}
            <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="ja">日本語</el-dropdown-item>
              <el-dropdown-item command="zh">简体中文</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <div v-if="authStore.token" class="notification-section" style="margin-right: 20px;">
          <el-popover
            placement="bottom"
            :width="350"
            trigger="click"
            @show="handlePopoverShow"
          >
            <template #reference>
              <div class="notification-btn" style="cursor: pointer;">
                <el-badge :value="authStore.unreadCount" :max="99" :hidden="authStore.unreadCount === 0" class="item">
                  <el-icon :size="20"><Bell /></el-icon>
                </el-badge>
              </div>
            </template>
            <!-- Popover Content -->
            <div class="popover-header" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
              <span style="font-weight: bold;">{{ t('header.notifications') }}</span>
              <el-button link type="primary" size="small" @click="handleMarkAllRead" :disabled="notifications.length === 0">{{ t('header.markAllRead') }}</el-button>
            </div>
            <div v-loading="loading" class="popover-body" style="max-height: 300px; overflow-y: auto;">
              <div v-if="notifications.length === 0" style="text-align: center; color: #999; padding: 20px 0;">
                {{ t('header.noNotifications') }}
              </div>
              <div v-else>
                <div v-for="item in notifications" :key="item.id" class="pop-notif-item" :class="{ 'is-read': item.isRead }" @click="handleNotifClick(item)">
                  <div class="notif-text" style="font-size: 13px;">
                    <span style="font-weight:bold; color:#1890ff; margin-right:5px;">{{ item.senderName }}</span>
                    <span>{{ getActionText(item.type) }}</span>
                  </div>
                  <div class="notif-desc" v-if="item.content">
                    "{{ item.content }}"
                  </div>
                  <div class="notif-time">{{ new Date(item.createdAt).toLocaleString() }}</div>
                  <div class="unread-dot" v-if="!item.isRead"></div>
                </div>
              </div>
            </div>
          </el-popover>
        </div>

        <div v-if="authStore.token" class="auth-section">
          <el-dropdown>
            <span class="el-dropdown-link user-btn">
              {{ authStore.userInfo?.nickname || t('header.settings') }} ▾
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="logout">{{ t('header.logout') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div v-else class="auth-section">
          <router-link to="/auth/login" class="login-btn">
            {{ t('header.login') }}
          </router-link>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { Search, Bell, ArrowDown } from '@element-plus/icons-vue'
import { useAuthStore } from '../../store/auth'
import { getNotificationList, markAllAsRead, markAsRead, NotificationVO } from '../../api/notification'
import { ElMessage } from 'element-plus'

/**
 * AppHeaderコンポーネント
 * - ロゴ、検索、言語切替、ログイン状態の管理を行う
 */

const { t, locale } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

const searchQuery = ref('')

// 現在の言語ラベルを算出
const currentLangLabel = computed(() => {
  return locale.value === 'zh' ? '简体中文' : '日本語'
})

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push({ path: '/search', query: { q: searchQuery.value.trim() } })
  }
}

// 言語切り替え処理 (ドロップダウン)
const handleLangChange = (command: string) => {
  locale.value = command
}

// Notifications Logic
const loading = ref(false)
const notifications = ref<NotificationVO[]>([])

const handlePopoverShow = async () => {
  loading.value = true
  try {
    const res = await getNotificationList(1, 20)
    notifications.value = res.records
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getActionText = (type: string) => {
  switch (type) {
    case 'LIKE_NEWS':
      return 'あなたの記事に「いいね」しました'
    case 'LIKE_COMMENT':
      return 'あなたのコメントに「いいね」しました'
    case 'REPLY_COMMENT':
      return 'あなたのコメントに返信しました'
    default:
      return 'あなたとやり取りしました'
  }
}

const handleNotifClick = async (item: NotificationVO) => {
  if (!item.isRead) {
    try {
      await markAsRead(item.id)
      item.isRead = true
      if (authStore.unreadCount > 0) {
        authStore.unreadCount--
      }
    } catch (e) {
      console.error(e)
    }
  }
  if (item.type === 'LIKE_NEWS') {
    router.push(`/news/${item.sourceId}`)
  } else {
    ElMessage.info('詳細は該当記事をご確認ください')
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead()
    notifications.value.forEach(n => n.isRead = true)
    authStore.unreadCount = 0
    ElMessage.success('すべて既読にしました')
  } catch (error) {
    ElMessage.error('操作に失敗しました')
  }
}

// ログアウト処理
const logout = () => {
  authStore.clearAuth()
  router.push('/auth/login')
}
</script>

<style scoped>
.app-header {
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 15px 0;
}

.header-inner {
  min-height: 40px;
}

.logo-text {
  font-size: 28px;
  font-weight: bold;
  color: #ff0033; /* Yahoo風の赤いロゴ色 */
  letter-spacing: -1px;
}

.search-box {
  flex: 1;
  max-width: 450px;
  margin: 0 40px;
  display: flex;
  flex-direction: column;
}

.search-tabs {
  display: flex;
  gap: 15px;
  margin-bottom: 5px;
}

.search-tabs a {
  color: #333;
  font-size: 13px;
  text-decoration: none;
  font-weight: bold;
}

.search-tabs a.active {
  color: #ff0033;
}

.search-tabs a:hover {
  text-decoration: underline;
}

:deep(.el-input-group__append) {
  background-color: #0044cc;
  color: white;
  border: none;
}

:deep(.el-input-group__append:hover) {
  background-color: #0033aa;
}

.user-btn, .login-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #333;
  font-size: 14px;
  cursor: pointer;
}

.login-btn:hover, .user-btn:hover, .notification-btn:hover {
  color: #0044cc;
  text-decoration: underline;
}

.notification-btn {
  color: #333;
  display: flex;
  align-items: center;
  margin-top: 5px;
}

.pop-notif-item {
  padding: 10px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  position: relative;
  transition: background-color 0.3s;
}
.pop-notif-item:last-child {
  border-bottom: none;
}
.pop-notif-item:hover {
  background-color: #fafafa;
}
.pop-notif-item.is-read {
  opacity: 0.6;
}
.notif-desc {
  font-size: 12px;
  color: #666;
  background-color: #f5f5f5;
  padding: 4px 8px;
  border-radius: 4px;
  margin: 4px 0;
}
.notif-time {
  font-size: 11px;
  color: #999;
}
.unread-dot {
  width: 6px;
  height: 6px;
  background-color: #ff4d4f;
  border-radius: 50%;
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
}
</style>
