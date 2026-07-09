<template>
  <div class="service-grid box">
    <div class="grid-container">
      <a v-for="(service, index) in services" :key="index" href="#" class="service-item">
        <div class="icon-wrapper" :style="{ backgroundColor: service.color }">
          <el-icon><component :is="service.icon" /></el-icon>
        </div>
        <span class="service-name">{{ service.name }}</span>
      </a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ShoppingCart, Money, Location, Reading, VideoPlay, Sunny, Ticket, Setting } from '@element-plus/icons-vue'

const services = [
  { name: 'ショッピング', icon: ShoppingCart, color: '#ff0033' },
  { name: 'オークション', icon: Money, color: '#ff9900' },
  { name: 'トラベル', icon: Location, color: '#00aaff' },
  { name: 'ニュース', icon: Reading, color: '#0044cc' },
  { name: '動画', icon: VideoPlay, color: '#ff3366' },
  { name: '天気', icon: Sunny, color: '#ffcc00' },
  { name: 'チケット', icon: Ticket, color: '#00cc66' },
  { name: '設定', icon: Setting, color: '#999999' }
]
</script>

<style scoped>
.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 15px;
  margin-bottom: 20px;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 15px;
}

.service-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  color: #333;
  transition: transform 0.2s;
}

.service-item:hover {
  transform: translateY(-2px);
}

.service-item:hover .service-name {
  color: #0044cc;
  text-decoration: underline;
}

.icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 5px;
  color: white;
  font-size: 20px;
}

.service-name {
  font-size: 12px;
  font-weight: bold;
}
</style>
