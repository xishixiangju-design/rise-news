<template>
  <div class="portal-wrapper">
    <AppHeader />
    <NavBar />
    <NewsTicker />

    <main class="container portal-main flex">
      <div class="content-left">
        <div class="search-header">
          <h2 class="search-title">
            <span class="keyword">「{{ currentKeyword }}」</span>の検索結果
          </h2>
          <p class="search-count" v-if="total > 0">約 {{ total }} 件</p>
        </div>

        <div v-if="loading" class="loading-state">
          <el-skeleton :rows="5" animated />
        </div>
        
        <div v-else-if="results.length === 0" class="empty-state">
          <el-empty :description="`「${currentKeyword}」に一致する情報は見つかりませんでした。`">
            <template #image>
              <el-icon :size="60" color="#c0c4cc"><Search /></el-icon>
            </template>
            <p class="empty-tips">別のキーワードでお試しください。</p>
          </el-empty>
        </div>

        <div v-else class="result-list">
          <div v-for="item in results" :key="item.id" class="result-item">
            <router-link :to="`/news/${item.id}`" class="item-link">
              <div class="item-img-wrapper" v-if="item.coverImg">
                <img :src="item.coverImg" alt="cover" class="item-img" />
              </div>
              <div class="item-content">
                <h3 class="item-title">
                  <span class="vip-tag" v-if="item.isPremium === 1">VIP</span>
                  <span class="item-title-text" v-html="highlight(item.title, currentKeyword)"></span>
                </h3>
                <p class="item-summary" v-html="highlight(item.summary || item.content.substring(0, 100) + '...', currentKeyword)"></p>
                <div class="item-meta">
                  <span class="item-author">{{ item.authorName || 'Rise News' }}</span>
                  <span class="item-date">{{ new Date(item.createdAt).toLocaleDateString() }}</span>
                </div>
              </div>
            </router-link>
          </div>
          
          <div class="pagination-wrapper" v-if="total > pageSize">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="total"
              layout="prev, pager, next"
              @current-change="handlePageChange"
              background
            />
          </div>
        </div>
      </div>

      <aside class="content-right">
        <TrendKeywords />
      </aside>
    </main>
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import NavBar from '../../components/layout/NavBar.vue'
import NewsTicker from '../../components/news/NewsTicker.vue'
import TrendKeywords from '../../components/sidebar/TrendKeywords.vue'
import request from '../../utils/request'

const route = useRoute()
const router = useRouter()

const currentKeyword = ref('')
const loading = ref(false)
const results = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const fetchResults = async () => {
  const q = route.query.q as string
  if (!q) {
    results.value = []
    total.value = 0
    return
  }
  currentKeyword.value = q
  loading.value = true
  try {
    const res: any = await request.get(`/news/search?keyword=${encodeURIComponent(q)}&page=${currentPage.value}&size=${pageSize.value}`)
    if (res && res.records) {
      results.value = res.records
      total.value = res.total
    }
  } catch (error) {
    console.error('Failed to search news', error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  router.push({ path: '/search', query: { q: currentKeyword.value, page } })
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const highlight = (text: string, keyword: string) => {
  if (!text || !keyword) return text;
  const regex = new RegExp(`(${keyword})`, 'gi');
  return text.replace(regex, '<span style="color: #ff0033; font-weight: bold;">$1</span>');
}

onMounted(() => {
  if (route.query.page) {
    currentPage.value = parseInt(route.query.page as string)
  }
  fetchResults()
})

watch(() => route.query.q, () => {
  currentPage.value = 1
  fetchResults()
})
watch(() => route.query.page, (newPage) => {
  if (newPage) {
    currentPage.value = parseInt(newPage as string)
    fetchResults()
  }
})
</script>

<style scoped>
.portal-wrapper {
  background-color: #f5f6f6;
  min-height: 100vh;
}

.portal-main {
  display: flex;
  justify-content: space-between;
  padding-top: 20px;
  padding-bottom: 40px;
}

.content-left {
  width: 650px;
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 20px;
  min-height: 500px;
}

.content-right {
  width: 320px;
}

.search-header {
  border-bottom: 2px solid #ff0033;
  padding-bottom: 10px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.search-title {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.keyword {
  color: #ff0033;
}

.search-count {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.loading-state {
  padding: 20px 0;
}

.empty-state {
  padding: 50px 0;
}

.empty-tips {
  color: #999;
  font-size: 14px;
}

.result-list {
  display: flex;
  flex-direction: column;
}

.result-item {
  border-bottom: 1px dashed #e0e0e0;
  padding: 15px 0;
}

.result-item:last-child {
  border-bottom: none;
}

.item-link {
  display: flex;
  text-decoration: none;
  color: inherit;
}

.item-img-wrapper {
  width: 120px;
  height: 80px;
  flex-shrink: 0;
  margin-right: 15px;
  overflow: hidden;
}

.item-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.item-link:hover .item-img {
  transform: scale(1.05);
}

.item-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.item-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #0044cc;
  line-height: 1.4;
}

.item-link:hover .item-title-text {
  text-decoration: underline;
}

.vip-tag {
  background-color: #e6a23c;
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-right: 8px;
  vertical-align: middle;
}

.item-summary {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #444;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  margin-top: auto;
  font-size: 12px;
  color: #888;
  display: flex;
  gap: 15px;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>
