<template>
  <main class="page">
    <div class="login-signup-card">
      <img src="@/assets/logo.svg" alt="VerbaFix" class="logo-img" />
      <h1>{{t.welcomeBack}}</h1>
      <p class="text-1-1-rem" style="margin-top: 0.2rem">{{t.loginDesc}}</p>

      <form @submit.prevent="handleLogin" class="login-signup-form">
        <div class="field">
          <label>{{t.username}}</label>
          <input v-model="form.username" type="text" :placeholder=t.usernameDesc required />
        </div>
        <div class="field">
          <label>{{t.password}}</label>
          <input v-model="form.password" type="password" :placeholder=t.passwordDesc required />
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <button type="submit" class="btn-primary btn-form" :disabled="loading">
          <span v-if="!loading">{{t.login}}</span>
          <span v-else>{{t.signingIn}}</span>
        </button>
      </form>

      <p class="login-signup-footer">
        {{t.dontHaveAcc}} <a href="/register">{{t.signup}}</a>
      </p>
    </div>
  </main>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginUser } from '../api/auth.js'
import axios from "axios";
import {useLocale} from '@/composables/useLocale.js'

const {t} = useLocale()
const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = ref({ username: '', password: '' })

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    const data = await loginUser(form.value)
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role', data.role)
    try {
      const profile = await axios.get('http://localhost:8080/api/user/profile', {
        headers: { Authorization: `Bearer ${data.token}` }
      })
      localStorage.setItem('avatarUrl', profile.data.avatarUrl || '')
    } catch {
      localStorage.setItem('avatarUrl', '')
    }
    window.location.href = data.role === 'ADMIN' ? '/admin' : '/dashboard'
  } catch (e) {
    error.value = 'Invalid username or password'
  } finally {
    loading.value = false
  }
}
</script>

