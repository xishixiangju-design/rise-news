<template>
  <div class="profile-view">
    <AppHeader />
    <main class="container profile-main">
      <h2>个人中心</h2>
      <div v-if="authStore.userInfo" class="user-info-card">
        <el-descriptions border :column="1">
          <el-descriptions-item label="昵称">{{ authStore.userInfo.nickname }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ authStore.userInfo.email }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ getRoleName(authStore.userInfo.role) }}</el-descriptions-item>
          <el-descriptions-item label="VIP状态">
            <el-tag :type="authStore.userInfo.isPaid === 1 ? 'success' : 'info'">
              {{ authStore.userInfo.isPaid === 1 ? '已开通 VIP' : '未开通' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDate(authStore.userInfo.createdAt) }}</el-descriptions-item>
        </el-descriptions>

        <div class="actions-area mt-4">
          <!-- 只有 AUTHOR 或 ADMIN 才能看到发布文章按钮 -->
          <el-button 
            v-if="canPublish" 
            type="primary" 
            @click="goToPublish"
          >
            发布新文章
          </el-button>

          <!-- VIP 升级按钮 -->
          <el-button 
            v-if="authStore.userInfo.isPaid !== 1" 
            type="warning" 
            @click="paymentDialogVisible = true"
          >
            升级 VIP 解锁完整阅读
          </el-button>
        </div>
      </div>

      <!-- 内容管理区 -->
      <div v-if="authStore.userInfo" class="content-manage-area">
        <el-tabs v-model="activeTab" class="profile-tabs">
          <el-tab-pane :label="t('interaction.myCollections')" name="collections">
            <div class="list-container" v-loading="loadingCollections">
              <el-empty v-if="!collections.length" :description="t('interaction.emptyCollection')" />
              <div v-else class="list-wrapper">
                <div v-for="item in collections" :key="item.id" class="list-item">
                  <router-link :to="`/news/${item.id}`" class="item-link">
                    <div class="item-img-wrapper" v-if="item.coverImg">
                      <img :src="item.coverImg" alt="cover" class="item-img" />
                    </div>
                    <div class="item-content">
                      <h3 class="item-title">
                        <span class="vip-tag" v-if="item.isPremium === 1">VIP</span>
                        <span class="item-title-text">{{ item.title }}</span>
                      </h3>
                      <p class="item-summary">{{ item.summary || (item.content ? item.content.substring(0, 100) + '...' : '') }}</p>
                      <div class="item-meta">
                        <span class="item-date">{{ formatDate(item.createdAt) }}</span>
                      </div>
                    </div>
                  </router-link>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="我的文章" name="articles" v-if="canPublish">
            <div class="list-container" v-loading="loadingArticles">
              <el-empty v-if="!articles.length" description="暂无发布的文章" />
              <div v-else class="list-wrapper">
                <div v-for="item in articles" :key="item.id" class="list-item">
                  <router-link :to="`/news/${item.id}`" class="item-link">
                    <div class="item-img-wrapper" v-if="item.coverImg">
                      <img :src="item.coverImg" alt="cover" class="item-img" />
                    </div>
                    <div class="item-content">
                      <h3 class="item-title">
                        <span class="vip-tag" v-if="item.isPremium === 1">VIP</span>
                        <span class="item-title-text">{{ item.title }}</span>
                      </h3>
                      <p class="item-summary">{{ item.summary || (item.content ? item.content.substring(0, 100) + '...' : '') }}</p>
                      <div class="item-meta">
                        <span class="item-date">{{ formatDate(item.createdAt) }}</span>
                        <span class="item-views">阅读: {{ item.viewCount || 0 }}</span>
                        <span class="item-likes">点赞: {{ item.likeCount || 0 }}</span>
                      </div>
                    </div>
                  </router-link>
                  <div class="item-actions">
                    <el-button type="primary" size="small" @click="handleEditArticle(item.id)">编辑</el-button>
                    <el-button type="danger" size="small" @click="handleDeleteArticle(item.id)">删除</el-button>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div v-if="!authStore.userInfo">
        <el-skeleton :rows="3" animated />
      </div>
    </main>
    <AppFooter />

    <!-- 模拟支付弹窗 -->
    <el-dialog v-model="paymentDialogVisible" title="开通 Rise News VIP" width="400px" center>
      <div class="mock-payment-container">
        <h3 style="color: #e6a23c; margin-top: 0;">升级全站免密畅读</h3>
        <p style="color: #666; font-size: 14px; margin-bottom: 20px;">包年特惠：¥199 / 年</p>
        <div class="qrcode-placeholder">
          <img src="https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=RiseNewsVIP" alt="Payment QR" />
        </div>
        <p style="color: #999; font-size: 12px; margin-top: 10px;">请使用微信或支付宝扫码支付<br/>(此处为模拟支付，点击下方按钮直接成功)</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="paymentDialogVisible = false">取 消</el-button>
          <el-button type="primary" :loading="upgrading" @click="mockPayment">
            {{ upgrading ? '支付处理中...' : '我已完成支付' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../../store/auth'
import AppHeader from '../../components/layout/AppHeader.vue'
import AppFooter from '../../components/layout/AppFooter.vue'
import request from '../../utils/request'

const { t } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref('collections')
const collections = ref<any[]>([])
const articles = ref<any[]>([])
const loadingCollections = ref(false)
const loadingArticles = ref(false)
const upgrading = ref(false)
const paymentDialogVisible = ref(false)

const fetchCollections = async () => {
  loadingCollections.value = true
  try {
    const data: any = await request.get('/news/my-collections')
    if (data) collections.value = data
  } catch (error) {
    console.error('Failed to fetch collections', error)
  } finally {
    loadingCollections.value = false
  }
}

const fetchArticles = async () => {
  loadingArticles.value = true
  try {
    const data: any = await request.get('/news/my-articles')
    if (data) articles.value = data
  } catch (error) {
    console.error('Failed to fetch articles', error)
  } finally {
    loadingArticles.value = false
  }
}

onMounted(async () => {
  if (!authStore.userInfo) {
    await authStore.fetchUserInfo()
  }
  if (authStore.userInfo) {
    fetchCollections()
    if (canPublish.value) {
      fetchArticles()
    }
  }
})

const canPublish = computed(() => {
  const role = authStore.userInfo?.role;
  return role === 'AUTHOR' || role === 'ADMIN';
})

const goToPublish = () => {
  router.push('/profile/article/edit')
}

const mockPayment = async () => {
  upgrading.value = true
  // 模拟支付网络延迟
  setTimeout(async () => {
    try {
      const res = await request.post('/users/upgrade')
      if (res) {
        ElMessage.success('VIP 升级成功！感谢您的订阅。')
        await authStore.fetchUserInfo()
        paymentDialogVisible.value = false
      } else {
        ElMessage.error('支付状态异常，请重试')
      }
    } catch (error) {
      ElMessage.error('网络错误，升级失败')
    } finally {
      upgrading.value = false
    }
  }, 1500)
}

const handleEditArticle = (id: number) => {
  router.push(`/profile/article/edit/${id}`)
}

const handleDeleteArticle = (id: number) => {
  ElMessageBox.confirm('确定要删除这篇文章吗？操作不可恢复。', '删除提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/news/${id}`)
      ElMessage.success('删除成功')
      fetchArticles()
    } catch (error) {
      console.error('Delete failed', error)
    }
  }).catch(() => {})
}

const getRoleName = (role: string) => {
  const roleMap: Record<string, string> = {
    'USER': '普通用户',
    'AUTHOR': '作者',
    'ADMIN': '管理员'
  }
  return roleMap[role] || role
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '';
  const date = new Date(dateStr)
  return date.toLocaleString()
}
</script>

<style scoped>
.profile-view {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f6f6;
}
.profile-main {
  flex: 1;
  padding: 40px 20px;
  max-width: 800px;
  width: 100%;
  margin: 0 auto;
}
.user-info-card {
  margin-top: 20px;
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}
.actions-area {
  margin-top: 20px;
  display: flex;
  gap: 15px;
}
.mt-4 {
  margin-top: 20px;
}

/* Mock Payment */
.mock-payment-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px 0;
}
.qrcode-placeholder {
  width: 160px;
  height: 160px;
  border: 1px solid #eee;
  padding: 5px;
  background: #f9f9f9;
  border-radius: 8px;
}
.qrcode-placeholder img {
  width: 100%;
  height: 100%;
}

.content-manage-area {
  margin-top: 30px;
  background: #fff;
  padding: 20px 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.list-container {
  min-height: 200px;
}

.list-wrapper {
  display: flex;
  flex-direction: column;
}

.list-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px dashed #e0e0e0;
  padding: 15px 0;
}

.list-item:last-child {
  border-bottom: none;
}

.item-link {
  display: flex;
  text-decoration: none;
  color: inherit;
  flex: 1;
}

.item-img-wrapper {
  width: 120px;
  height: 80px;
  flex-shrink: 0;
  margin-right: 15px;
  overflow: hidden;
  border-radius: 4px;
}

.item-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.item-link:hover .item-img {
  transform: scale(1.05);
}

.item-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.item-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #0044cc;
  line-height: 1.4;
}

.item-link:hover .item-title-text {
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

.vip-tag {
  background-color: #e6a23c;
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-right: 8px;
  vertical-align: middle;
}

.item-summary {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  margin-top: auto;
  font-size: 12px;
  color: #999;
  display: flex;
  gap: 15px;
}

.item-actions {
  margin-left: 20px;
}
</style>
