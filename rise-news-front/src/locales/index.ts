import { createI18n } from 'vue-i18n'
import ja from './ja'
import zh from './zh'

const i18n = createI18n({
  legacy: false, // 使用 Vue 3 Composition API
  locale: 'ja',  // デフォルト言語を日本語に設定
  fallbackLocale: 'zh',
  messages: {
    ja,
    zh
  }
})

export default i18n
