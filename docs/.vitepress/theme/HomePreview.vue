<script setup lang="ts">
import { useData, withBase } from 'vitepress'

const { lang } = useData()
</script>

<template>
  <a
    class="preview"
    :href="withBase('/screenshots/README')"
    :aria-label="lang === 'zh-CN' ? '浏览应用截图' : 'Browse screenshots'"
  >
    <template v-if="lang === 'zh-CN'">
      <img src="../../screenshots/viewer-340642d/preview/zh-recording.jpg" alt="">
      <img src="../../screenshots/viewer-340642d/preview/zh-replay.jpg" alt="">
    </template>
    <template v-else>
      <img src="../../screenshots/viewer-340642d/preview/en-recording.jpg" alt="">
      <img src="../../screenshots/viewer-340642d/preview/en-replay.jpg" alt="">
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
  left: -3%;
  top: 4%;
  background: var(--vp-c-brand-1);
}

.preview::after {
  bottom: 13%;
  right: 1%;
  background: #e1fc83;
}

.preview img {
  position: absolute;
  width: 38%;
  top: -2%;
  border: 4px solid #073f39;
  border-radius: 13% / 6%;
  box-shadow: 0 12px 24px #073f3933;
}

.preview img:first-child {
  left: 14%;
  transform: rotate(-9deg);
  z-index: 1;
}

.preview img:last-child {
  right: 14%;
  transform: rotate(9deg);
}
</style>
