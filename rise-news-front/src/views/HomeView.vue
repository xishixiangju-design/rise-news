<template>
  <div class="portal-wrapper">
    <!-- ヘッダーとナビゲーション -->
    <AppHeader />
    <NavBar />
    <NewsTicker />

    <!-- メインコンテンツエリア -->
    <main class="container portal-main flex">
      <!-- 左中コンテンツ (トピックスやニュース一覧) -->
      <div class="content-left">
        <ServiceGrid />
        <TopicBoard />
        <NewsList />
      </div>

      <!-- 右側サイドバー (ランキングや天気) -->
      <aside class="content-right">
        <StockWidget />
        <TrendKeywords />
        <WeatherWidget />
        <SidebarRanking />
      </aside>
    </main>
    
    <!-- フッター (AppFooter) -->
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import AppHeader from '../components/layout/AppHeader.vue'
import AppFooter from '../components/layout/AppFooter.vue'
import NavBar from '../components/layout/NavBar.vue'
import ServiceGrid from '../components/layout/ServiceGrid.vue'
import TopicBoard from '../components/news/TopicBoard.vue'
import NewsList from '../components/news/NewsList.vue'
import NewsTicker from '../components/news/NewsTicker.vue'
import SidebarRanking from '../components/sidebar/SidebarRanking.vue'
import WeatherWidget from '../components/sidebar/WeatherWidget.vue'
import StockWidget from '../components/sidebar/StockWidget.vue'
import TrendKeywords from '../components/sidebar/TrendKeywords.vue'

/**
 * HomeViewコンポーネント (ポータルトップ画面)
 * - Yahoo! JAPAN Newsスタイルの高密度レイアウトを構築
 */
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
}

.content-right {
  width: 320px;
}
</style>
