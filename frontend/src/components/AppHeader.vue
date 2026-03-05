<template>
  <header class="header">
    <div class="header-inner">
      <a href="/" class="logo">
        <img src="@/assets/logo.svg" alt="VerbaFix" class="logo-img" />
        <span class="logo-text">erba<span class="accent">Fix</span></span>
      </a>
      <nav class="nav">

        <template v-if="!isLoggedIn">
          <a class="text-link-purple" href="/login">Log In</a>
          <a href="/register" class="btn-primary">Sign Up</a>
        </template>

        <template v-else>
          <a v-if="isAdmin" href="/admin" class="text-link-purple">Dashboard</a>
          <a v-else href="/dashboard" class="text-link-purple">Dashboard</a>

          <a href="/profile" class="avatar-nav">
            <img v-if="avatarUrl"
                 :src="`http://localhost:8080${avatarUrl}`"
                 class="avatar-nav-img" alt="avatar" />
            <div v-else class="avatar-nav-placeholder">
              {{ initials }}
            </div>
          </a>

          <a class="text-link-purple" @click="logout" style="cursor:pointer">Log Out</a>
        </template>

      </nav>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const username = computed(() => localStorage.getItem('username') || '')
const avatarUrl = computed(() => localStorage.getItem('avatarUrl') || '')
const initials = computed(() => {
  const name = localStorage.getItem('username') || ''
  return name.slice(0, 2).toUpperCase()
})
const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')

onMounted(() => {
  avatarUrl.value = localStorage.getItem('avatarUrl') || ''
})

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('avatarUrl')
  localStorage.removeItem('role')
  router.push('/')
  window.location.href = '/'
}

</script>

<style scoped>
.header {
  background: var(--color-bg-container);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--color-border);
  padding: 0 2rem;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}
.logo {
  display: flex;
  align-items: center;
  font-size: 1.3rem;
  font-weight: 700;
  text-decoration: none;
}

.logo-text { color: var(--color-text); }

.nav { display: flex; align-items: center; gap: 1.5rem; font-size: 0.9rem; }
.avatar-nav { display: flex; align-items: center; }
.avatar-nav-img {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--color-primary);
  transition: border-color 0.2s;
}
.avatar-nav-img:hover { border-color: var(--color-primary-hover); }
.avatar-nav-placeholder {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 700;
  color: white;
  border: 2px solid var(--color-border-hover);
  transition: border-color 0.2s;
}
.avatar-nav-placeholder:hover { border-color: var(--color-primary-hover); }


</style>
