<script setup lang="ts">
import { useData, withBase } from 'vitepress'

const { lang } = useData()
</script>

<template>
  <a
    class="preview"
    :href="withBase(lang === 'zh-CN' ? '/zh/screenshots/README' : '/screenshots/README')"
    :aria-label="lang === 'zh-CN' ? '浏览应用截图' : 'Browse screenshots'"
  >
    <template v-if="lang === 'zh-CN'">
      <img src="../../screenshots/current/zh-tablet/preview/recording.jpg" alt="">
      <img src="../../screenshots/current/zh-phone/preview/dark.jpg" alt="">
    </template>
    <template v-else>
      <img src="../../screenshots/current/en-tablet/preview/recording.jpg" alt="">
      <img src="../../screenshots/current/en-phone/preview/dark.jpg" alt="">
    </template>
  </a>
</template>

<style scoped>
.preview {
  position: absolute;
  inset: 0;
  margin: auto;
  width: min(96%, 490px);
  aspect-ratio: 1.2;
  border-radius: 44% 56% 60% 40% / 58% 43% 57% 42%;
  background: #97e2c4;
}

.preview::before,
.preview::after {
  content: '';
  position: absolute;
  width: 14%;
  aspect-ratio: 1;
  clip-path: polygon(50% 0, 63% 36%, 100% 50%, 63% 64%, 50% 100%, 37% 64%, 0 50%, 37% 36%);
}

.preview::before {
  left: 5%;
  top: -5%;
  background: var(--vp-c-brand-1);
}

.preview::after {
  bottom: 9%;
  left: 38%;
  background: #e1fc83;
}

.preview img {
  position: absolute;
  border: 4px solid #073f39;
  box-shadow: 0 12px 24px #073f3933;
}

.preview img:first-child {
  top: 10%;
  left: 0;
  width: 91%;
  border-radius: 5% / 8%;
  transform: rotate(-3deg);
}

.preview img:last-child {
  right: 1%;
  bottom: 2%;
  width: 29%;
  border-radius: 13% / 6%;
  transform: rotate(5deg);
}
</style>
