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
        <p>{{ t('auth.registerTitle') }}</p>
      </div>
      
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="rules"
        class="auth-form"
        @submit.prevent="handleRegister"
      >
        <el-form-item prop="nickname">
          <el-input 
            v-model="registerForm.nickname" 
            :placeholder="t('auth.nicknamePlaceholder')" 
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input 
            v-model="registerForm.email" 
            :placeholder="t('auth.emailPlaceholder')" 
            size="large"
            :prefix-icon="Message"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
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
            {{ t('auth.registerBtn') }}
          </el-button>
        </el-form-item>
        
        <div class="auth-links">
          <span class="text-muted">{{ t('auth.hasAccount') }}</span>
          <router-link to="/auth/login" class="link">{{ t('auth.goToLogin') }}</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Message, Lock, User, ArrowDown } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const { t, locale } = useI18n()
const router = useRouter()

// 言語のラベル計算と切り替え処理
const currentLangLabel = computed(() => {
  return locale.value === 'zh' ? '简体中文' : '日本語'
})
const handleLangChange = (command: string) => {
  locale.value = command
}

const registerFormRef = ref<FormInstance>()
const loading = ref(false)

const registerForm = reactive({
  email: '',
  password: '',
  nickname: ''
})

const rules = reactive<FormRules>({
  nickname: [
    { required: true, message: 'Please input your nickname', trigger: 'blur' },
    { min: 2, max: 20, message: 'Length should be 2 to 20', trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Please input your email', trigger: 'blur' },
    { type: 'email', message: 'Please input a valid email', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: 'Please input your password', trigger: 'blur' },
    { min: 6, message: 'Password must be at least 6 characters', trigger: 'blur' }
  ]
})

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/auth/register', registerForm)
        ElMessage.success(t('auth.registerSuccess'))
        router.push('/auth/login')
      } catch (error: any) {
        ElMessage.error(error.message || t('auth.registerFailed'))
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
