<template>
  <main class="page">
    <div class="login-signup-card">
      <img src="@/assets/logo.svg" alt="VerbaFix" class="logo-img" />
      <h1>{{t.createAcc}}</h1>
      <p class="text-1-1-rem" style="margin-top: 0.2rem">{{t.signupDesc}}</p>

      <form @submit.prevent="handleRegister" class="login-signup-form">
        <div class="field">
          <label>{{t.username}}</label>
          <input v-model="form.username" type="text" :placeholder=t.usernameDescSignup required/>
        </div>
        <div class="field">
          <label>Email</label>
          <input v-model="form.email" type="email" :placeholder=t.emailDesc required/>
        </div>
        <div class="field">
          <label>{{t.password}}</label>
          <input v-model="form.password" type="password" :placeholder=t.passwordDescSignup required/>
        </div>
        <div class="field">
          <label>{{t.confirmPassword}}</label>
          <input v-model="form.confirm" type="password" :placeholder=t.confirmPasswordDesc required/>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <button type="submit" class="btn-primary btn-form" style="margin-top: 0.5rem" :disabled="loading">
          <span v-if="!loading">{{t.signup}}</span>
          <span v-else>{{t.signingUp}}</span>
        </button>
      </form>

      <p class="login-signup-footer" style="margin-top: 1.5rem" >
        {{t.alreadyHaveAcc}} <a href="/login">{{t.login}}</a>
      </p>
    </div>
  </main>
</template>

<script setup>
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {registerUser} from '../api/auth.js'
import {useLocale} from '@/composables/useLocale.js'

const {t} = useLocale()
const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = ref({username: '', email: '', password: '', confirm: ''})


async function handleRegister() {
  error.value = ''
  if (form.value.password !== form.value.confirm) {
    error.value = 'Passwords do not match'
    return
  }
  loading.value = true
  try {
    const data = await registerUser({
      username: form.value.username,
      email: form.value.email,
      password: form.value.password
    })
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    await router.push('/dashboard')
    window.location.href = '/dashboard'
  } catch (e) {
    error.value = 'Username or email already taken'
  } finally {
    loading.value = false
  }
}
</script>

