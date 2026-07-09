<template>
  <div class="comment-section box">
    <div class="comment-header">
      <h2 class="comment-title">{{ t('interaction.commentsArea') }} ({{ totalComments }})</h2>
    </div>

    <!-- 评论输入区 (顶级) -->
    <div class="comment-input-area">
      <div v-if="authStore.token" class="input-wrapper">
        <el-input
          v-model="newComment"
          type="textarea"
          :rows="3"
          :placeholder="t('interaction.commentPlaceholder')"
          class="comment-textarea"
        />
        <div class="input-actions">
          <el-button type="primary" @click="publishComment(null, newComment, () => newComment = '')" :loading="isPublishing">{{ t('interaction.publishComment') }}</el-button>
        </div>
      </div>
      <div v-else class="login-prompt">
        {{ t('interaction.pleaseLoginToReply').split('登录')[0] }}<router-link to="/auth/login">{{ t('auth.loginBtn') }}</router-link>{{ t('interaction.pleaseLoginToReply').split('登录')[1] || '' }}
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list">
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-meta">
          <span class="comment-user">{{ comment.nickname || t('interaction.anonymous') }}</span>
          <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
        </div>
        
        <div class="comment-body">
          {{ comment.content }}
        </div>
        
        <div class="comment-actions">
          <span class="action-btn" @click="likeComment(comment)">
            <el-icon><svg viewBox="0 0 24 24" width="1em" height="1em" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"></path></svg></el-icon> {{ comment.likeCount || 0 }}
          </span>
          <span class="action-btn reply-btn" @click="toggleReply(comment.id)">{{ t('interaction.reply') }}</span>
        </div>

        <!-- 顶级评论的内联回复框 -->
        <div v-if="activeReplyId === comment.id && authStore.token" class="inline-reply-box">
          <el-input v-model="replyText" type="textarea" :rows="2" :placeholder="t('interaction.reply') + ' @' + (comment.nickname || t('interaction.anonymous'))" />
          <div class="inline-reply-actions">
            <el-button size="small" @click="activeReplyId = null">{{ t('interaction.cancel') }}</el-button>
            <el-button size="small" type="primary" @click="publishComment(comment.id, replyText, () => { activeReplyId = null; replyText = ''; })" :loading="isPublishing">{{ t('interaction.reply') }}</el-button>
          </div>
        </div>

        <!-- 子评论 (楼中楼) -->
        <div v-if="comment.replies && comment.replies.length > 0" class="replies-list">
          <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
            <div class="reply-meta">
              <span class="comment-user">{{ reply.nickname || t('interaction.anonymous') }}</span>
              <span v-if="reply.parentNickname && reply.parentNickname !== comment.nickname" class="reply-to">
                {{ t('interaction.reply') }} @{{ reply.parentNickname }}
              </span>
              <span class="comment-time">{{ formatDate(reply.createdAt) }}</span>
            </div>
            <div class="comment-body">{{ reply.content }}</div>
            <div class="comment-actions">
              <span class="action-btn" @click="likeComment(reply)">
                <el-icon><svg viewBox="0 0 24 24" width="1em" height="1em" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"></path></svg></el-icon> {{ reply.likeCount || 0 }}
              </span>
              <span class="action-btn reply-btn" @click="toggleReply(reply.id)">{{ t('interaction.reply') }}</span>
            </div>
            
            <!-- 子评论的内联回复框 -->
            <div v-if="activeReplyId === reply.id && authStore.token" class="inline-reply-box">
              <el-input v-model="replyText" type="textarea" :rows="2" :placeholder="t('interaction.reply') + ' @' + (reply.nickname || t('interaction.anonymous'))" />
              <div class="inline-reply-actions">
                <el-button size="small" @click="activeReplyId = null">{{ t('interaction.cancel') }}</el-button>
                <el-button size="small" type="primary" @click="publishComment(reply.id, replyText, () => { activeReplyId = null; replyText = ''; })" :loading="isPublishing">{{ t('interaction.reply') }}</el-button>
              </div>
            </div>
          </div>
        </div>

      </div>

      <div v-if="comments.length === 0" class="no-comments">
        {{ t('interaction.noComments') }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useAuthStore } from '../../store/auth'

const { t } = useI18n()
const props = defineProps<{
  newsId: number
}>()

const authStore = useAuthStore()

const comments = ref<any[]>([])
const newComment = ref('')

const activeReplyId = ref<number | null>(null)
const replyText = ref('')
const isPublishing = ref(false)

const totalComments = computed(() => {
  let count = comments.value.length
  comments.value.forEach(c => {
    if (c.replies) count += c.replies.length
  })
  return count
})

const fetchComments = async () => {
  try {
    const data: any = await request.get(`/comments/list?newsId=${props.newsId}`)
    if (data) {
      comments.value = data
    }
  } catch (error) {
    console.error('Failed to fetch comments', error)
  }
}

const toggleReply = (id: number) => {
  if (!authStore.token) {
    ElMessage.warning(t('interaction.pleaseLoginToReply'))
    return
  }
  if (activeReplyId.value === id) {
    activeReplyId.value = null
  } else {
    activeReplyId.value = id
    replyText.value = ''
  }
}

const publishComment = async (parentId: number | null, text: string, callback: () => void) => {
  if (!text.trim()) {
    ElMessage.warning(t('interaction.commentEmptyError'))
    return
  }

  isPublishing.value = true
  try {
    const payload = {
      newsId: props.newsId,
      content: text,
      parentId: parentId
    }

    await request.post('/comments/publish', payload)
    ElMessage.success(t('interaction.publishSuccess'))
    callback()
    fetchComments() // 重新拉取列表
  } catch (error) {
    console.error('Failed to publish comment', error)
    ElMessage.error(t('interaction.publishFailed'))
  } finally {
    isPublishing.value = false
  }
}

const likeComment = async (comment: any) => {
  if (!authStore.token) {
    ElMessage.warning(t('interaction.pleaseLoginToLike'))
    return
  }
  
  try {
    const res: any = await request.post(`/comments/${comment.id}/like`)
    if (res) {
      comment.likeCount = (comment.likeCount || 0) + 1
      ElMessage.success(t('interaction.likeSuccess'))
    } else {
      comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1)
    }
  } catch (error) {
    console.error('Failed to like comment', error)
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  if (props.newsId) {
    fetchComments()
  }
})
</script>

<style scoped>
.box {
  background: #fff;
  border: 1px solid #dcdcdc;
  padding: 0;
  margin-bottom: 20px;
}

.comment-header {
  background-color: #f2f2f2;
  padding: 12px 20px;
  border-bottom: 1px solid #dcdcdc;
}

.comment-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0;
  color: #333;
}

.comment-input-area {
  padding: 20px;
  border-bottom: 1px solid #dcdcdc;
  background-color: #fafafa;
}

.input-actions {
  margin-top: 10px;
  text-align: right;
}

.login-prompt {
  text-align: center;
  color: #666;
  font-size: 14px;
  padding: 20px 0;
}

.login-prompt a {
  color: #0044cc;
  font-weight: bold;
  margin: 0 5px;
}

.comment-list {
  padding: 0;
}

.comment-item {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-meta, .reply-meta {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.comment-user {
  font-weight: bold;
  color: #0044cc;
  font-size: 13px;
}

.reply-to {
  font-size: 12px;
  color: #888;
}

.comment-time {
  color: #999;
  font-size: 12px;
  margin-left: auto;
}

.comment-body {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 10px;
  white-space: pre-wrap;
}

.comment-actions {
  display: flex;
  gap: 15px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 13px;
  cursor: pointer;
}

.action-btn:hover {
  color: #ff0033;
}

.reply-btn {
  color: #0044cc;
}

.replies-list {
  margin-top: 15px;
  padding: 10px 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.reply-item {
  padding: 10px 0;
  border-bottom: 1px dashed #e4e4e4;
}

.reply-item:last-child {
  border-bottom: none;
}

.inline-reply-box {
  margin-top: 10px;
  padding: 10px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.inline-reply-actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.no-comments {
  text-align: center;
  padding: 30px;
  color: #999;
  font-size: 14px;
}
</style>
