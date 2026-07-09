<template>
  <div class="news-list box" v-loading="loading">
    <h2 class="section-title">{{ t('main.newsList') }}</h2>
    
    <ul class="list">
      <li v-for="(item, index) in list" :key="index" class="list-item">
        <router-link :to="`/news/${item.id}`" class="item-link">
          <span class="vip-tag" v-if="item.isPremium === 1">VIP</span>
          <span class="item-title">{{ item.title }}</span>
          <span class="item-time" v-if="item.isNew">New</span>
        </router-link>
      </li>
    </ul>

    <div class="more-btn">
      <a href="#">{{ t('main.readMore') }} &rsaquo;</a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import request from '../../utils/request'

/**
 * NewsListコンポーネント
 * - トピックス以下のニュース一覧を高密度で表示する
 */

const { t } = useI18n()
const route = useRoute()

const list = ref<any[]>([])
const loading = ref(false)

const fetchNews = async () => {
  loading.value = true
  try {
    const categoryId = route.query.category;
    let url = '/news/list?page=1&size=6';
    if (categoryId) {
      url += `&categoryId=${categoryId}`;
    }
    const data: any = await request.get(url)
    if (data) {
      // Assuming response wraps the list directly, or if it's a paginated object
      list.value = Array.isArray(data) ? data : (data.records || [])
    }
  } catch (error) {
    console.error('Failed to fetch news', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchNews()
})

watch(() => route.query.category, () => {
  fetchNews()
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
  border-bottom: 1px solid #dcdcdc;
  padding-bottom: 10px;
  margin-top: 0;
  margin-bottom: 10px;
  font-weight: bold;
}

.list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.list-item {
  border-bottom: 1px dashed #e0e0e0;
}

.list-item:last-child {
  border-bottom: none;
}

.item-link {
  display: flex;
  align-items: center;
  padding: 12px 0;
  color: #333;
}

.item-title {
  font-size: 14px;
}

.item-time {
  background-color: #ff0033;
  color: white;
  font-size: 10px;
  padding: 2px 5px;
  border-radius: 2px;
  margin-left: 8px;
  font-weight: bold;
}

.vip-tag {
  background-color: #e6a23c;
  color: white;
  font-size: 10px;
  padding: 2px 5px;
  border-radius: 2px;
  margin-right: 8px;
  font-weight: bold;
}

.item-link:hover .item-title {
  color: #0044cc;
  text-decoration: underline;
}

.more-btn {
  text-align: right;
  margin-top: 15px;
}

.more-btn a {
  font-size: 13px;
  color: #0044cc;
  font-weight: bold;
}
</style>
