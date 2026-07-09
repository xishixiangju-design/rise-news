<template>
  <div class="news-ticker">
    <div class="container ticker-inner">
      <div class="ticker-label">速報</div>
      <div class="ticker-content">
        <marquee scrollamount="5" scrolldelay="100">
          【ニュース速报】本日未明、東京都内で大規模な停電が発生。現在復旧作業中。 / 【スポーツ】日本代表が劇的な逆転勝利！ / 【経済】日経平均株価が一時39,000円台を回復。
        </marquee>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * NewsTicker: Scrolling breaking news banner.
 */
</script>

<style scoped>
.news-ticker {
  background-color: #fff;
  border-bottom: 1px solid #dcdcdc;
  padding: 8px 0;
  margin-bottom: 15px;
}

.ticker-inner {
  display: flex;
  align-items: center;
  height: 20px;
}

.ticker-label {
  background-color: #ff0033;
  color: white;
  font-weight: bold;
  font-size: 12px;
  padding: 2px 8px;
  margin-right: 15px;
  border-radius: 2px;
  white-space: nowrap;
}

.ticker-content {
  flex: 1;
  font-size: 13px;
  color: #0044cc;
  overflow: hidden;
}

.ticker-content marquee {
  cursor: pointer;
}

.ticker-content marquee:hover {
  text-decoration: underline;
}
</style>
