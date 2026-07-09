<template>
  <div class="weather-widget box">
    <h2 class="section-title">{{ t('sidebar.weather') }}</h2>
    <div class="weather-content">
      <div class="city">{{ t('sidebar.tokyo') }}</div>
      <div class="weather-icon">☀️</div>
      <div class="temp">
        <span class="high">28°</span> / <span class="low">19°</span>
      </div>
      <div class="rain-chance">降水 10%</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

/**
 * WeatherWidgetコンポーネント
 * - 右側サイドバーの天気予報ビジュアルプレースホルダー
 */

const { t } = useI18n()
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

.weather-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px;
  background-color: #f8fbff;
  border: 1px solid #e6f0fa;
}

.city {
  font-size: 14px;
  font-weight: bold;
}

.weather-icon {
  font-size: 24px;
}

.temp {
  font-size: 14px;
  font-weight: bold;
}

.temp .high {
  color: #ff0033;
}

.temp .low {
  color: #0044cc;
}

.rain-chance {
  font-size: 12px;
  color: #666;
}
</style>
