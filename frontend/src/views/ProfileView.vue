<template>
  <main class="page">
    <div class="profile-card card-column">

      <div class="avatar-section">
        <div class="avatar-wrapper">
          <img v-if="profile.avatarUrl"
               :src="`http://localhost:8080${profile.avatarUrl}`"
               class="avatar-img" alt="avatar"/>
          <div v-else class="avatar-placeholder">
            {{ initials }}
          </div>
          <label class="avatar-upload-btn" title="Change avatar">
            📷
            <input type="file" accept="image/*" @change="uploadAvatar" hidden/>
          </label>
        </div>
        <h2>{{ profile.username }}</h2>
        <p>{{ profile.email }}</p>
      </div>

      <div class="divider"></div>

      <form class="profile-form" @submit.prevent="updateProfile">
        <h3>{{ t.editProfile }}</h3>
        <div class="field">
          <label>{{ t.newUsername }}</label>
          <input v-model="form.username" type="text" :placeholder=t.newUsernameDesc />
        </div>

        <div class="field">
          <label>{{ t.currentPassword }}</label>
          <input v-model="form.currentPassword" type="password" :placeholder=t.currentPasswordDesc />
        </div>

        <div class="field">
          <label>{{ t.newPassword }}</label>
          <input v-model="form.newPassword" type="password" :placeholder=t.newPasswordDesc />
        </div>

        <p v-if="error" class="error-msg">{{ error }}</p>
        <p v-if="success" class="success-msg">{{ success }}</p>

        <button type="submit" class="btn-primary btn-form" :disabled="loading">
          {{ loading ? t.saving : t.saveChanges }}
        </button>
      </form>

    </div>
  </main>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import api from '../api/axios.js'
import {useLocale} from '@/composables/useLocale.js'

const {t} = useLocale()
const profile = ref({username: '', email: '', avatarUrl: null})
const form = ref({username: '', currentPassword: '', newPassword: ''})
const error = ref('')
const success = ref('')
const loading = ref(false)

const initials = computed(() => {
  return profile.value.username?.slice(0, 2).toUpperCase() || '??'
})

onMounted(async () => {
  const res = await api.get('/api/user/profile')
  profile.value = res.data
})

async function updateProfile() {
  error.value = ''
  success.value = ''
  loading.value = true
  try {
    const res = await api.put('/api/user/profile', form.value)
    profile.value = res.data

    localStorage.setItem('username', res.data.username)
    if (res.data.token) {
      localStorage.setItem('token', res.data.token)
    }
    success.value = 'Profile updated successfully!'
    form.value = {username: '', currentPassword: '', newPassword: ''}
  } catch (e) {
    error.value = e.response?.data?.message || 'Something went wrong'
  } finally {
    loading.value = false
  }
}

async function uploadAvatar(e) {
  const file = e.target.files[0]
  if (!file) return
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await api.post('/api/user/avatar', formData, {
      headers: {'Content-Type': 'multipart/form-data'}
    })
    profile.value = res.data
    localStorage.setItem('avatarUrl', res.data.avatarUrl)
    success.value = 'Avatar updated!'
  } catch (e) {
    error.value = 'Failed to upload avatar'
  }
}
</script>

<style scoped>
.profile-card {
  width: 100%;
  max-width: 480px;
  padding: 2rem;
  margin-top: 2rem;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.avatar-wrapper {
  position: relative;
}

.avatar-img {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--color-primary);
}

.avatar-placeholder {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  font-weight: 700;
  color: white;
  border: 3px solid var(--color-border-hover);
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--color-bg-container);
  border: 1px solid var(--color-border);
  border-radius: 50%;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 0.75rem;
  transition: border-color 0.2s;
}

.avatar-upload-btn:hover {
  border-color: var(--color-primary);
}

.divider {
  width: 100%;
  height: 1px;
  background: var(--color-border);
  margin: 0.5rem 0;
}

.profile-form {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.profile-form h3 {
  color: var(--color-text);
  margin-bottom: 0.5rem;
}

.success-msg {
  color: var(--color-success);
  font-size: 0.9rem;
  text-align: center;
}
</style>
