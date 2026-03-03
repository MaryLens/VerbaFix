<template>
  <main class="page">
    <div class="login-signup-card">
      <img src="@/assets/logo.svg" alt="VerbaFix" class="logo-img" />
      <h1>Create account</h1>
      <p class="text-1-1-rem" style="margin-top: 0.2rem">Start improving your speech today</p>

      <form @submit.prevent="handleRegister" class="login-signup-form">
        <div class="field">
          <label>Username</label>
          <input v-model="form.username" type="text" placeholder="Choose a username" required/>
        </div>
        <div class="field">
          <label>Email</label>
          <input v-model="form.email" type="email" placeholder="Enter your email" required/>
        </div>
        <div class="field">
          <label>Password</label>
          <input v-model="form.password" type="password" placeholder="Create a password" required/>
        </div>
        <div class="field">
          <label>Confirm Password</label>
          <input v-model="form.confirm" type="password" placeholder="Repeat your password" required/>
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>

        <button type="submit" class="btn-primary btn-form" style="margin-top: 0.5rem" :disabled="loading">
          <span v-if="!loading">Create Account</span>
          <span v-else>⏳ Creating...</span>
        </button>
      </form>

      <p class="login-signup-footer" style="margin-top: 1.5rem" >
        Already have an account? <a href="/login">Sign In</a>
      </p>
    </div>
  </main>
</template>

<script setup>
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {registerUser} from '../api/auth.js'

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

