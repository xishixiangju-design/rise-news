<template>
  <footer class="app-footer">
    <div class="footer-container">
      <div class="footer-links">
        <a href="#">プライバシーポリシー</a>
        <a href="#">利用規約</a>
        <a href="#">免責事項</a>
        <a href="#">会社概要</a>
        <a href="#">ヘルプ・お問い合わせ</a>
      </div>
      <div class="footer-copyright">
        &copy; 2026 rise-news JAPAN Corporation. All Rights Reserved.
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
</script>

<style scoped>
.app-footer {
  background-color: #f2f2f2;
  border-top: 1px solid #dcdcdc;
  padding: 30px 0;
  margin-top: 40px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.footer-links {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.footer-links a {
  color: #333;
  font-size: 12px;
  text-decoration: none;
}

.footer-links a:hover {
  color: #0044cc;
  text-decoration: underline;
}

.footer-copyright {
  font-size: 11px;
  color: #666;
}
</style>
