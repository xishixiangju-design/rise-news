<template>
  <div class="trend-keywords box">
    <div class="header">
      <span class="title">急上昇ワード</span>
    </div>
    <ul class="keyword-list">
      <li v-for="(word, index) in keywords" :key="index" class="keyword-item">
        <span class="rank" :class="{ 'top-rank': index < 3 }">{{ index + 1 }}</span>
        <a href="javascript:void(0)" class="word" @click="goToSearch(word)">{{ word }}</a>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../../utils/request'

const keywords = ref<string[]>([])
const router = useRouter()

const fetchTrending = async () => {
  try {
    const res: any = await request.get('/news/search/trending?limit=10')
    if (res && res.length > 0) {
      keywords.value = res
    } else {
      // Fallback or empty state
      keywords.value = ['暫定トレンドなし']
    }
  } catch (e) {
    console.error(e)
    keywords.value = ['暫定トレンドなし']
  }
}

const goToSearch = (word: string) => {
  if (word === '暫定トレンドなし') return
  router.push({ path: '/search', query: { q: word } })
}

onMounted(() => {
  fetchTrending()
})
</script>

<style scoped>
.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 15px;
  margin-bottom: 20px;
}

.header {
  border-bottom: 1px solid #e0e0e0;
  padding-bottom: 8px;
  margin-bottom: 10px;
}

.title {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.keyword-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.keyword-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
}

.keyword-item:last-child {
  margin-bottom: 0;
}

.rank {
  display: inline-block;
  width: 20px;
  font-weight: bold;
  color: #888;
  text-align: center;
  margin-right: 10px;
}

.top-rank {
  color: #ff0033;
}

.word {
  color: #0044cc;
  text-decoration: none;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.word:hover {
  text-decoration: underline;
}
</style>
