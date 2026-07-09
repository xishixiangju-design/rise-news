<template>
  <div class="sidebar-ranking box">
    <h2 class="section-title">{{ t('sidebar.accessRanking') }}</h2>
    <ol class="ranking-list">
      <li v-for="(item, index) in rankings" :key="item.id || index" class="ranking-item">
        <div class="rank-num" :class="{'top-three': index < 3}">{{ index + 1 }}</div>
        <router-link :to="`/news/${item.id}`" class="rank-link">
          <span class="vip-tag" v-if="item.isPremium === 1">VIP</span>
          <span class="rank-title-text">{{ item.title || item }}</span>
        </router-link>
      </li>
    </ol>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import request from '../../utils/request'

/**
 * SidebarRankingコンポーネント
 * - 右側サイドバーのアクセスランキングを表示する
 */

const { t } = useI18n()

const rankings = ref<any[]>([])

const fetchRankings = async () => {
  try {
    const data: any = await request.get('/news/ranking?limit=5')
    if (data) {
      rankings.value = data
    }
  } catch (error) {
    console.error('Failed to fetch rankings', error)
  }
}

onMounted(() => {
  fetchRankings()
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
  font-size: 15px;
  background-color: #f2f2f2;
  padding: 8px 10px;
  margin-top: 0;
  margin-bottom: 10px;
  font-weight: bold;
  border-top: 2px solid #333;
}

.ranking-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.ranking-item {
  display: flex;
  align-items: flex-start;
  padding: 10px 0;
  border-bottom: 1px dashed #e0e0e0;
}

.ranking-item:last-child {
  border-bottom: none;
}

.rank-num {
  width: 24px;
  height: 24px;
  background-color: #999;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  font-size: 14px;
  margin-right: 10px;
  flex-shrink: 0;
}

.rank-num.top-three {
  background-color: #ff0033; /* Top 3 is highlighted */
}

.rank-link {
  font-size: 13px;
  line-height: 1.4;
  color: #333;
}

.rank-link:hover {
  color: #0044cc;
}

.rank-link:hover .rank-title-text {
  text-decoration: underline;
}

.vip-tag {
  background-color: #e6a23c;
  color: white;
  font-size: 10px;
  padding: 1px 4px;
  border-radius: 2px;
  margin-right: 4px;
  vertical-align: top;
}
</style>
