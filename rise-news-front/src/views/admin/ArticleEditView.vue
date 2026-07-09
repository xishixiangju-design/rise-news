<template>
  <div class="article-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑文章' : '发布新文章' }}</span>
          <div class="actions">
            <el-button @click="router.back()">返回</el-button>
            <el-button type="info" @click="handleSave('DRAFT')">保存草稿</el-button>
            <el-button type="primary" @click="handleSave('PUBLISHED')">发布文章</el-button>
          </div>
        </div>
      </template>

      <el-form :model="form" label-width="80px">
        <el-form-item label="文章标题" required>
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" required>
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option
                  v-for="item in categories"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="封面图片">
              <el-upload
                class="cover-uploader"
                action="/api/upload"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleCoverSuccess"
                :before-upload="beforeUpload"
              >
                <img v-if="form.coverImg" :src="form.coverImg" class="cover-image" />
                <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="文章摘要（可选）" />
        </el-form-item>

        <el-form-item label="付费文章">
          <el-switch v-model="form.isPremium" :active-value="1" :inactive-value="0" active-text="是" inactive-text="否" />
        </el-form-item>

        <el-form-item label="正文" required>
          <MdEditor v-model="form.content" style="height: 500px" @onUploadImg="handleUploadImg" />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

const route = useRoute()
const router = useRouter()
const isEdit = ref(false)

const form = ref({
  id: undefined,
  title: '',
  categoryId: undefined,
  coverImg: '',
  summary: '',
  content: '',
  status: 'DRAFT',
  isPremium: 0
})

const categories = ref<any[]>([])

const fetchCategories = async () => {
  try {
    const res = await axios.get('/api/categories/list')
    if (res.data.code === 200) {
      categories.value = res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchArticle = async (id: string) => {
  try {
    const res = await axios.get(`/api/news/${id}`)
    if (res.data.code === 200 && res.data.data) {
      const data = res.data.data
      form.value = {
        id: data.id,
        title: data.title,
        categoryId: data.categoryId,
        coverImg: data.coverImg,
        summary: data.summary,
        content: data.content,
        status: data.status,
        isPremium: data.isPremium || 0
      }
    } else {
      ElMessage.error('获取文章失败')
    }
  } catch (e) {
    ElMessage.error('网络错误')
  }
}

onMounted(() => {
  fetchCategories()
  const id = route.params.id as string
  if (id) {
    isEdit.value = true
    fetchArticle(id)
  }
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const handleCoverSuccess = (res: any) => {
  if (res.code === 200) {
    form.value.coverImg = res.data
    ElMessage.success('上传封面成功')
  } else {
    ElMessage.error(res.message || '上传封面失败')
  }
}

const beforeUpload = (file: any) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
  }
  return isImage && isLt5M
}

const handleUploadImg = async (files: File[], callback: (urls: string[]) => void) => {
  const urls = await Promise.all(
    files.map(async (file) => {
      const formData = new FormData()
      formData.append('file', file)
      const token = localStorage.getItem('token')
      const config = token ? { headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'multipart/form-data' } } : {}
      
      try {
        const res = await axios.post('/api/upload', formData, config)
        if (res.data.code === 200) {
          return res.data.data
        } else {
          ElMessage.error(res.data.message || '上传失败')
        }
      } catch (error) {
        console.error('Upload failed', error)
        ElMessage.error('上传出错')
      }
      return ''
    })
  )
  callback(urls.filter(url => url !== ''))
}

const handleSave = async (status: string) => {
  if (!form.value.title) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.value.categoryId) {
    ElMessage.warning('请选择分类')
    return
  }
  if (!form.value.content) {
    ElMessage.warning('请输入正文内容')
    return
  }

  form.value.status = status

  try {
    let res
    const token = localStorage.getItem('token')
    const config = token ? { headers: { Authorization: `Bearer ${token}` } } : {}

    if (isEdit.value) {
      res = await axios.put(`/api/news/${form.value.id}`, form.value, config)
    } else {
      res = await axios.post('/api/news', form.value, config)
    }

    if (res.data.code === 200) {
      ElMessage.success(status === 'PUBLISHED' ? '发布成功' : '草稿保存成功')
      // Import and use authStore
      const authStore = (await import('../../store/auth')).useAuthStore()
      if (authStore.userInfo?.role === 'ADMIN') {
        router.push('/admin/articles')
      } else {
        router.push('/profile')
      }
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (e) {
    ElMessage.error('网络错误')
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.actions {
  display: flex;
  gap: 10px;
}

/* Cover Uploader Styles */
.cover-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.cover-uploader:hover {
  border-color: var(--el-color-primary);
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}

.cover-image {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}
</style>
