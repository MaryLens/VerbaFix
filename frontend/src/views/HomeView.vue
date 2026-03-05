<template>
  <main class="page">
    <div class="container-column">
      <h1 class="app-name">Speech Analysis Powered by AI</h1>
      <p class="text-1-1-rem" style="margin-top: 1rem">Upload your audio or video — VerbaFix will detect filler words,
        stutters and pauses, and
        generate a detailed report</p>
    </div>

    <div class="card-to-hover upload-card">
      <div class="upload-inner" @dragover.prevent @drop.prevent="handleDrop" :class="{ dragging: isDragging }">
        <div v-if="!file" class="upload-placeholder" @click="triggerFileInput">
          <div class="upload-icon">📂</div>
          <p class="text-with-link" style="font-size: 1.3rem">Drag & drop your file here or <span style="cursor: pointer">browse</span></p>
          <p class="text-0-9-rem" style="margin-top: 0.5rem; color: var(--color-text-purple)">Supported formats: MP3, WAV, MP4 · up to 500 MB</p>
          <input ref="fileInput" type="file" accept=".mp3,.wav,.mp4" @change="handleFileSelect" hidden/>
        </div>

        <div v-else class="container-column" style="width: 100%;">
          <div class="container-row" style="width: 100%; max-width: 800px;">
            <span class="file-icon">🎵</span>
            <div class="container-column" style="text-align: start">
              <p class="text-1-1-rem">{{ file.name }}</p>
              <p class="text-0-9-rem" style="color: var(--color-text-purple)">{{ formatSize(file.size) }}</p>
            </div>
            <button class="remove-btn" @click="removeFile">✕</button>
          </div>
          <button class="btn-primary btn-form" style="font-size: 1.2rem; margin-top: 1rem; width: 100%;max-width: 800px;" @click="analyze" :disabled="loading">
            <span v-if="!loading">🔍 Analyze Speech</span>
            <span v-else>⏳ Processing...</span>
          </button>
        </div>
      </div>
    </div>

    <div class="container-row" style="margin-top: 2rem; gap: 1.5rem; align-items: stretch;">
      <div class="card-column" v-for="f in features" :key="f.title">
        <span class="feature-icon">{{ f.icon }}</span>
        <h3>{{ f.title }}</h3>
        <p class="text-0-9-rem" style="color: var(--color-text-purple); text-align: center">{{ f.desc }}</p>
      </div>
    </div>
  </main>
</template>

<script setup>
import {ref} from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const file = ref(null)
const loading = ref(false)
const isDragging = ref(false)
const fileInput = ref(null)

const router = useRouter()

const features = [
  {
    icon: '🔎',
    title: 'Filler Words',
    desc: 'Detects "um", "uh", "like" and other filler words with exact count and position'
  },
  {icon: '⏸️', title: 'Pauses & Stutters', desc: 'Analyzes pause duration and frequency, detects stuttering patterns'},
  {
    icon: '📊',
    title: 'Detailed Report',
    desc: 'Get a PDF report with full statistics and recommendations to improve your speech'
  },
  {
    icon: '✨',
    title: 'Audio Cleanup',
    desc: 'Automatically removes noise and filler words, producing an enhanced version of your recording'
  },
]

function triggerFileInput() {
  fileInput.value.click()
}

function handleFileSelect(e) {
  file.value = e.target.files[0]
}

function handleDrop(e) {
  file.value = e.dataTransfer.files[0]
}

function removeFile() {
  file.value = null
}

function formatSize(bytes) {
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

async function analyze() {
  loading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file.value)

    const res = await axios.post('http://localhost:8080/api/audio/upload', formData, {
      headers: {
        Authorization: `Bearer ${localStorage.getItem('token')}`,
        'Content-Type': 'multipart/form-data'
      }
    })

    const audioId = res.data.id

    await axios.post(`http://localhost:8080/api/audio/${audioId}/analyze`, {}, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    router.push(`/analysis/${audioId}`)
  } catch (e) {
    alert('Error uploading file. Please log in.')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.app-name {
  font-size: 2.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, var(--purple-hot), var(--purple-cold));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.upload-card {
  margin-top: 1.5rem;
  border: 2px dashed var(--color-border);
  width: 100%;
  align-items: center;
}
.upload-inner {
  padding: 2rem;
}

.upload-placeholder {
  text-align: center;
}

.upload-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.file-icon {
  font-size: 2rem;
}

.remove-btn {
  margin-left: auto;
  background: none;
  border: none;
  color: var(--color-primary);
  font-size: 1.2rem;
  cursor: pointer;
}

.remove-btn:hover {
  color: var(--color-primary-hover);
}

.feature-icon {
  font-size: 1.8rem;
}
</style>
