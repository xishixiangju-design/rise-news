<template>
  <div class="news-detail-page">
    <AppHeader />
    <NavBar />

    <div class="container main-content flex">
      <!-- 左侧主体：新闻内容 + 评论区 -->
      <div class="content-left">
        <div class="news-article box">
          <h1 class="news-title">
            <span class="vip-tag" v-if="news.isPremium === 1">VIP</span>
            {{ news.title }}
          </h1>
          <div class="news-meta">
            <span class="news-author" v-if="news.authorName">作者: {{ news.authorName }}</span>
            <span class="news-time">时间: {{ formatDate(news.createdAt) }}</span>
            <span class="news-source">来源: {{ news.source || 'Rise News' }}</span>
            <span class="news-views" v-if="news.viewCount !== undefined">阅读: {{ news.viewCount }}</span>
          </div>
          
          <div class="news-cover" v-if="news.coverImg">
            <img :src="news.coverImg" alt="Cover Image" />
          </div>

          <div class="news-body" :class="{ 'is-premium-denied': news.premiumAccessDenied }">
            <MdPreview :modelValue="news.content || ''" editorId="news-preview" />
            <div class="paywall-overlay" v-if="news.premiumAccessDenied">
              <div class="paywall-content">
                <el-icon class="paywall-icon"><Lock /></el-icon>
                <h3>此为付费专享文章</h3>
                <p>升级 VIP 会员即可阅读完整内容，并解锁更多专属特权</p>
                <el-button type="primary" size="large" @click="$router.push('/profile')">立即升级 VIP</el-button>
              </div>
            </div>
          </div>
          
          <div class="news-actions">
            <el-button 
              :type="isLiked ? 'primary' : 'default'" 
              :plain="!isLiked"
              round 
              @click="toggleLike"
              class="action-btn"
            >
              <el-icon><svg viewBox="0 0 24 24" width="1em" height="1em" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"></path></svg></el-icon>
              {{ isLiked ? t('interaction.liked') : t('interaction.like') }} {{ news.likeCount || 0 }}
            </el-button>

            <el-button 
              :type="isCollected ? 'warning' : 'default'" 
              :plain="!isCollected"
              round 
              @click="toggleCollect"
              class="action-btn"
            >
              <el-icon><svg viewBox="0 0 24 24" width="1em" height="1em" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"></path></svg></el-icon>
              {{ isCollected ? t('interaction.collected') : t('interaction.collect') }}
            </el-button>
          </div>
        </div>

        <!-- 评论区组件 -->
        <CommentSection :newsId="newsId" />
      </div>

      <!-- 右侧边栏 -->
      <div class="content-right">
        <SidebarRanking />
      </div>
    </div>

    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Lock } from '@element-plus/icons-vue'
import request from '../../utils/request'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import AppHeader from '../../components/layout/AppHeader.vue'
import NavBar from '../../components/layout/NavBar.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import SidebarRanking from '../../components/sidebar/SidebarRanking.vue'
import CommentSection from '../../components/news/CommentSection.vue'
import { useAuthStore } from '../../store/auth'

const { t } = useI18n()
const route = useRoute()
const authStore = useAuthStore()
const newsId = Number(route.params.id)

const news = ref<any>({
  title: 'Loading...',
  content: '',
  createdAt: '',
  likeCount: 0
})

const isLiked = ref(false)
const isCollected = ref(false)

const fetchNewsDetail = async (id: number) => {
  try {
    const data: any = await request.get(`/news/${id}`)
    if (data) {
      news.value = data
    }
  } catch (error) {
    console.error('Failed to fetch news detail', error)
  }
}

const fetchLikeStatus = async (id: number) => {
  if (!authStore.token) return
  try {
    const status: any = await request.get(`/news/${id}/like-status`)
    isLiked.value = !!status
  } catch (error) {
    console.error('Failed to fetch like status', error)
  }
}

const fetchCollectStatus = async (id: number) => {
  if (!authStore.token) return
  try {
    const status: any = await request.get(`/news/${id}/collect-status`)
    isCollected.value = !!status
  } catch (error) {
    console.error('Failed to fetch collect status', error)
  }
}

const toggleLike = async () => {
  if (!authStore.token) {
    ElMessage.warning(t('interaction.pleaseLoginToLike'))
    return
  }
  // Optimistic update
  const originalState = isLiked.value
  isLiked.value = !isLiked.value
  news.value.likeCount = isLiked.value ? (news.value.likeCount + 1) : Math.max(0, news.value.likeCount - 1)

  try {
    const result: any = await request.post(`/news/${newsId}/like`)
    isLiked.value = !!result
  } catch (error) {
    // Revert on failure
    isLiked.value = originalState
    news.value.likeCount = isLiked.value ? (news.value.likeCount + 1) : Math.max(0, news.value.likeCount - 1)
  }
}

const toggleCollect = async () => {
  if (!authStore.token) {
    ElMessage.warning(t('interaction.pleaseLoginToCollect'))
    return
  }
  // Optimistic update
  const originalState = isCollected.value
  isCollected.value = !isCollected.value

  try {
    const result: any = await request.post(`/news/${newsId}/collect`)
    isCollected.value = !!result
    if (result) {
      ElMessage.success(t('interaction.collectSuccess'))
    } else {
      ElMessage.info(t('interaction.cancelCollect'))
    }
  } catch (error) {
    // Revert on failure
    isCollected.value = originalState
    ElMessage.error('操作失败')
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  if (newsId) {
    fetchNewsDetail(newsId)
    fetchLikeStatus(newsId)
    fetchCollectStatus(newsId)
  }
})

watch(() => route.params.id, (newId) => {
  if (newId) {
    fetchNewsDetail(Number(newId))
    fetchLikeStatus(Number(newId))
    fetchCollectStatus(Number(newId))
  }
})
</script>

<style scoped>
.main-content {
  margin-top: 20px;
  align-items: flex-start;
  gap: 20px;
}

.content-left {
  flex: 1;
  min-width: 0; /* prevent flex blowout */
}

.content-right {
  width: 320px;
  flex-shrink: 0;
}

.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 25px;
  margin-bottom: 20px;
}

.news-title {
  font-size: 24px;
  font-weight: bold;
  color: #1a1a1a;
  line-height: 1.4;
  margin-bottom: 15px;
}

.vip-tag {
  background-color: #e6a23c;
  color: white;
  font-size: 14px;
  padding: 3px 8px;
  border-radius: 4px;
  margin-right: 10px;
  vertical-align: middle;
}

.news-meta {
  font-size: 13px;
  color: #666;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.news-meta span {
  margin-right: 15px;
}

.news-cover {
  margin-bottom: 20px;
  text-align: center;
}

.news-cover img {
  max-width: 100%;
  height: auto;
}

.action-btn {
  font-size: 15px;
  padding: 10px 25px;
}

.news-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  position: relative;
}

.news-actions {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.is-premium-denied {
  overflow: hidden;
  max-height: 500px; /* or auto depending on truncation */
}

.paywall-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 300px;
  background: linear-gradient(to bottom, rgba(255,255,255,0) 0%, rgba(255,255,255,0.9) 30%, #fff 100%);
  display: flex;
  justify-content: center;
  align-items: flex-end;
  padding-bottom: 30px;
  z-index: 10;
}

.paywall-content {
  text-align: center;
  background: #fdf5e6;
  border: 1px solid #faecd8;
  padding: 30px 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.paywall-icon {
  font-size: 40px;
  color: #e6a23c;
  margin-bottom: 10px;
}

.paywall-content h3 {
  color: #e6a23c;
  margin-top: 0;
  margin-bottom: 10px;
}

.paywall-content p {
  color: #666;
  margin-bottom: 20px;
  font-size: 14px;
}

/* 简单的响应式调整 */
@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  .content-right {
    width: 100%;
  }
}
</style>
