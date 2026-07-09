<template>
  <div class="topic-board box" v-loading="loading">
    <h2 class="section-title">{{ t('main.topics') }}</h2>
    
    <div class="topic-main">
      <router-link :to="`/news/${mainNews.id}`" class="img-wrapper">
        <img :src="mainNews.coverImg" alt="Topic Image" class="topic-img" />
      </router-link>
      <div class="topic-content">
        <router-link :to="`/news/${mainNews.id}`" class="topic-link">
          <h3 class="topic-title">
            <span class="vip-tag" v-if="mainNews.isPremium === 1">VIP</span>
            <span class="topic-title-text">{{ mainNews.title }}</span>
          </h3>
        </router-link>
        <p class="topic-desc">{{ mainNews.summary || '詳細情報なし' }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import request from '../../utils/request'

/**
 * TopicBoardコンポーネント
 * - メインの焦点ニュースを大きな画像と共に表示する
 */

const { t } = useI18n()
const route = useRoute()

const mainNews = ref<any>({
  title: 'Loading...',
  summary: '...',
  coverImg: 'https://picsum.photos/600/350'
})

const loading = ref(false)

const fetchFocusNews = async () => {
  loading.value = true
  try {
    const categoryId = route.query.category;
    let url = '/news/focus';
    if (categoryId) {
      url += `?categoryId=${categoryId}`;
    }
    const data: any = await request.get(url)
    if (data && data.length > 0) {
      mainNews.value = data[0]
      if (!mainNews.value.coverImg) {
        mainNews.value.coverImg = 'https://picsum.photos/600/350'
      }
    } else {
      mainNews.value = {
        title: '暂无焦点新闻',
        summary: '当前分类下暂无推荐',
        coverImg: 'https://picsum.photos/600/350'
      }
    }
  } catch (error) {
    console.error('Failed to fetch focus news', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchFocusNews()
})

watch(() => route.query.category, () => {
  fetchFocusNews()
})
</script>

<style scoped>
.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 15px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  border-left: 5px solid #ff0033;
  padding-left: 10px;
  margin-top: 0;
  margin-bottom: 15px;
  font-weight: bold;
}

.topic-main {
  display: flex;
  flex-direction: column;
}

.img-wrapper {
  width: 100%;
  height: 300px;
  overflow: hidden;
  margin-bottom: 15px;
}

.topic-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.topic-img:hover {
  transform: scale(1.02);
}

.topic-title {
  font-size: 20px;
  margin: 0 0 10px 0;
  color: #1a1a1a;
  font-weight: bold;
}

.topic-link:hover .topic-title-text {
  color: #0044cc;
  cursor: pointer;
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

.topic-desc {
  font-size: 14px;
  color: #666;
  margin: 0;
  line-height: 1.5;
}
</style>
