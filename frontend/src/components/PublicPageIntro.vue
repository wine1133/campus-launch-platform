<template>
  <section class="public-intro">
    <div class="container intro-grid">
      <div>
        <span class="eyebrow">{{ eyebrow }}</span>
        <h1 class="display">{{ title }}</h1>
      </div>
      <div class="intro-side">
        <p>{{ text }}</p>
        <span v-if="meta">{{ meta }}</span>
      </div>
    </div>
  </section>
</template>

<script setup>
defineProps({ eyebrow: String, title: String, text: String, meta: String })
</script>

<style scoped>
.public-intro { padding: 80px 0 66px; background: var(--ink); color: var(--white); }
.intro-grid { display: grid; grid-template-columns: 1.1fr .9fr; gap: 80px; align-items: end; }
.public-intro .eyebrow { color: var(--mint); }
.public-intro h1 { margin: 19px 0 0; font-size: clamp(52px, 7vw, 92px); white-space: pre-line; }
.intro-side { padding-bottom: 8px; }
.intro-side p { margin: 0; color: rgba(255,255,255,.58); font-size: 14px; }
.intro-side span { display: inline-block; margin-top: 20px; color: var(--yellow); font-size: 11px; font-weight: 700; }
@media (max-width: 800px) {
  .public-intro { padding: 60px 0 50px; }
  .intro-grid { grid-template-columns: 1fr; gap: 28px; }
}
</style>
