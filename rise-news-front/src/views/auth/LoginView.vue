<template>
  <div class="auth-container">
    <div class="lang-switch-wrapper">
      <el-dropdown trigger="click" @command="handleLangChange">
        <span class="el-dropdown-link lang-btn">
          {{ currentLangLabel }}
          <el-icon class="el-icon--right"><arrow-down /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="ja">日本語</el-dropdown-item>
            <el-dropdown-item command="zh">简体中文</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <div class="auth-box">
      <div class="brand">
        <h1>JAPAN News</h1>
        <p>{{ t('auth.loginTitle') }}</p>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="rules"
        class="auth-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="email">
          <el-input 
            v-model="loginForm.email" 
            :placeholder="t('auth.emailPlaceholder')" 
            size="large"
            :prefix-icon="Message"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            :placeholder="t('auth.passwordPlaceholder')" 
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            native-type="submit" 
            class="submit-btn" 
            :loading="loading"
          >
            {{ t('auth.loginBtn') }}
          </el-button>
        </el-form-item>
        
        <div class="auth-links">
          <span class="text-muted">{{ t('auth.noAccount') }}</span>
          <router-link to="/auth/register" class="link">{{ t('auth.goToRegister') }}</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Message, Lock, ArrowDown } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useAuthStore } from '../../store/auth'

const { t, locale } = useI18n()
const router = useRouter()
const authStore = useAuthStore()

// 言語のラベル計算と切り替え処理
const currentLangLabel = computed(() => {
  return locale.value === 'zh' ? '简体中文' : '日本語'
})
const handleLangChange = (command: string) => {
  locale.value = command
}

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  email: '',
  password: ''
})

const rules = reactive<FormRules>({
  email: [
    { required: true, message: 'Please input your email', trigger: 'blur' },
    { type: 'email', message: 'Please input a valid email', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: 'Please input your password', trigger: 'blur' },
    { min: 6, message: 'Password must be at least 6 characters', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res: any = await request.post('/auth/login', loginForm)
        if (res.token) {
          authStore.setToken(res.token)
          ElMessage.success(t('auth.loginSuccess'))
          router.push('/')
        }
      } catch (error: any) {
        ElMessage.error(error.message || t('auth.loginFailed'))
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f2f2f2;
  font-family: 'Hiragino Kaku Gothic ProN', 'Meiryo', sans-serif;
  position: relative;
}

.lang-switch-wrapper {
  position: absolute;
  top: 20px;
  right: 20px;
  background: white;
  padding: 5px 10px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.lang-btn {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #333;
}


.auth-box {
  width: 100%;
  max-width: 400px;
  padding: 30px;
  background: #fff;
  border: 1px solid #dcdcdc;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.brand {
  text-align: center;
  margin-bottom: 25px;
  border-bottom: 2px solid #ff0033;
  padding-bottom: 15px;
}

.brand h1 {
  font-size: 24px;
  font-weight: bold;
  margin: 0;
  color: #ff0033;
}

.brand p {
  color: #666;
  margin-top: 5px;
  font-size: 14px;
}

.auth-form {
  margin-top: 15px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: bold;
  background-color: #ff0033;
  border-color: #ff0033;
  border-radius: 2px;
}

.submit-btn:hover {
  background-color: #cc0029;
  border-color: #cc0029;
}

.auth-links {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
}

.text-muted {
  color: #666;
}

.link {
  color: #0044cc;
  text-decoration: none;
  font-weight: normal;
  margin-left: 5px;
}

.link:hover {
  text-decoration: underline;
}
</style>
