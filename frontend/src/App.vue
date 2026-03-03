<template>
  <div class="app">
    <AppHeader />
    <RouterView />
    <AppFooter />
  </div>
</template>

<script setup>
import AppHeader from './components/AppHeader.vue'
import AppFooter from './components/AppFooter.vue'
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: 'Segoe UI', sans-serif;
  background: #0f0a1e;
  color: #e8e0f5;
  min-height: 100vh;
}
.app { display: flex; flex-direction: column; min-height: 100vh; }
</style>
