<template>
  <div class="stock-widget box">
    <div class="header">
      <span class="title">株価・為替</span>
      <a href="#" class="detail-link">詳細</a>
    </div>
    <div class="stock-content">
      <div class="stock-item">
        <span class="label">日経平均</span>
        <span class="value down">38,500.12</span>
        <span class="change down">-120.45</span>
      </div>
      <div class="stock-item">
        <span class="label">USD/JPY</span>
        <span class="value up">151.20</span>
        <span class="change up">+0.50</span>
      </div>
      <div class="stock-item">
        <span class="label">EUR/JPY</span>
        <span class="value up">164.80</span>
        <span class="change up">+0.30</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * StockWidget: Static widget showing stock indices and exchange rates.
 */
</script>

<style scoped>
.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 15px;
  margin-bottom: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e0e0e0;
  padding-bottom: 8px;
  margin-bottom: 10px;
}

.title {
  font-size: 14px;
  font-weight: bold;
  color: #333;
}

.detail-link {
  font-size: 12px;
  color: #0044cc;
  text-decoration: none;
}

.detail-link:hover {
  text-decoration: underline;
}

.stock-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stock-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  font-family: 'Arial', sans-serif;
}

.label {
  color: #666;
  width: 70px;
}

.value {
  font-weight: bold;
  flex: 1;
  text-align: right;
  padding-right: 10px;
}

.change {
  width: 60px;
  text-align: right;
}

.up {
  color: #cc0000; /* Red is often used for UP in Japan/China context, or green. Let's use red for UP, green for DOWN */
}

.down {
  color: #008800; /* Green for DOWN */
}
</style>
