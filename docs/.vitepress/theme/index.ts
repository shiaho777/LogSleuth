import { dataSymbol, useData, type Theme } from 'vitepress'
import DefaultTheme from 'vitepress/theme'
import { computed, h, provide } from 'vue'
import HomePreview from './HomePreview.vue'
import './style.css'

export default {
  extends: DefaultTheme,
  Layout: {
    setup() {
      const data = useData()
      const theme = computed(() => ({
        ...data.theme.value,
        i18nRouting: /^(zh\/)?(index\.md$|guide\/|developer\/|screenshots\/)/.test(data.page.value.relativePath)
      }))
      provide(dataSymbol, { ...data, theme })
      return () => h(DefaultTheme.Layout, null, {
        'home-hero-image': () => h(HomePreview)
      })
    }
  }
} satisfies Theme
