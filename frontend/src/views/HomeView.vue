<template>
  <main class="page">
    <div class="container-column">
      <h1 class="app-name">Speech Analysis Powered by AI</h1>
      <p class="text-1-1-rem" style="margin-top: 1rem">Upload your audio or video — VerbaFix will detect filler words,
        stutters and pauses, and generate a detailed report</p>
    </div>

    <div class="card-to-hover upload-card">
      <div class="mode-tabs">
        <button :class="['tab-btn', mode === 'upload' ? 'tab-active' : '']" @click="switchMode('upload')">
          📂 Upload File
        </button>
        <button :class="['tab-btn', mode === 'record' ? 'tab-active' : '']" @click="switchMode('record')">
          🎙️ Record Audio
        </button>
      </div>

      <div v-if="mode === 'upload'" class="upload-body">
        <div v-if="!file" class="upload-placeholder" @click="triggerFileInput"
             @dragover.prevent="isDragging = true"
             @dragleave.prevent="isDragging = false"
             @drop.prevent="handleDrop"
             :class="{ dragging: isDragging }">
          <div class="upload-icon">📂</div>
          <p style="font-size: 1.1rem">Drag & drop or <span class="browse-link">browse file</span></p>
          <p class="text-0-9-rem" style="margin-top: 0.5rem; color: var(--color-text-purple)">
            MP3, WAV, MP4 · up to 500 MB
          </p>
          <input ref="fileInput" type="file" accept=".mp3,.wav,.mp4" @change="handleFileSelect" hidden />
        </div>

        <div v-else class="file-selected">
          <div class="file-info">
            <span class="file-icon">🎵</span>
            <div>
              <p class="text-1-1-rem">{{ file.name }}</p>
              <p class="text-0-9-rem" style="color: var(--color-text-purple)">{{ formatSize(file.size) }}</p>
            </div>
          </div>
          <div class="container-row" style="gap: 0.8rem; margin-top: 1rem">
            <button class="btn-outline" style="flex: 1" @click="removeFile">✕ Remove</button>
            <button class="btn-primary" style="flex: 2" @click="analyze" :disabled="loading">
              {{ loading ? '⏳ Processing...' : '🔍 Analyze Speech' }}
            </button>
          </div>
        </div>
      </div>

      <!-- RECORD -->
      <div v-if="mode === 'record'" class="upload-body" style="text-align: center">
        <div v-if="!recordedBlob">
          <div class="upload-icon">{{ isRecording ? '🔴' : '🎙️' }}</div>
          <p class="text-1-1-rem">
            {{ isRecording ? 'Recording... ' + formatTime(recordSeconds) : 'Press button to start recording' }}
          </p>
          <div style="margin-top: 1.2rem">
            <button v-if="!isRecording" class="btn-primary" style="font-size: 1.1rem; padding: 0.7rem 2rem" @click="startRecording">
              🎙️ Start Recording
            </button>
            <button v-else class="stop-btn" @click="stopRecording">
              ⏹ Stop Recording
            </button>
          </div>
        </div>

        <div v-else class="file-selected">
          <p class="text-1-1-rem" style="margin-bottom: 0.8rem">✅ Recording ready</p>
          <audio controls :src="recordedUrl" style="width: 100%; max-width: 500px"></audio>
          <div class="container-row" style="gap: 0.8rem; margin-top: 1rem">
            <button class="btn-outline" style="flex: 1" @click="resetRecording">🔄 Re-record</button>
            <button class="btn-primary" style="flex: 2" @click="analyzeRecorded" :disabled="loading">
              {{ loading ? '⏳ Processing...' : '🔍 Analyze Speech' }}
            </button>
          </div>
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
const mode = ref('upload')

const isRecording = ref(false)
const recordedBlob = ref(null)
const recordedUrl = ref('')
const recordSeconds = ref(0)
let mediaRecorder = null
let recordChunks = []
let timerInterval = null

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
function switchMode(newMode) {
  mode.value = newMode
  file.value = null
  recordedBlob.value = null
  recordedUrl.value = ''
  recordSeconds.value = 0
  if (isRecording.value) {
    mediaRecorder?.stop()
    isRecording.value = false
    clearInterval(timerInterval)
  }
}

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

function formatTime(s) {
  const m = Math.floor(s / 60).toString().padStart(2, '0')
  const sec = (s % 60).toString().padStart(2, '0')
  return `${m}:${sec}`
}

async function startRecording() {
  const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
  mediaRecorder = new MediaRecorder(stream)
  recordChunks = []
  recordSeconds.value = 0

  mediaRecorder.ondataavailable = e => recordChunks.push(e.data)
  mediaRecorder.onstop = () => {
    const blob = new Blob(recordChunks, { type: 'audio/wav' })
    recordedBlob.value = blob
    recordedUrl.value = URL.createObjectURL(blob)
    stream.getTracks().forEach(t => t.stop())
  }

  mediaRecorder.start()
  isRecording.value = true
  timerInterval = setInterval(() => recordSeconds.value++, 1000)
}

function stopRecording() {
  mediaRecorder.stop()
  isRecording.value = false
  clearInterval(timerInterval)
}

function resetRecording() {
  recordedBlob.value = null
  recordedUrl.value = ''
  recordSeconds.value = 0
}

async function analyzeRecorded() {
  loading.value = true
  try {
    const formData = new FormData()
    formData.append('file', recordedBlob.value, 'recording.wav')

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
    alert('Error. Please log in.')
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
.mode-tabs {
  display: flex;
  border-bottom: 1px solid var(--color-border);
  width: 100%;
}

.tab-btn {
  flex: 1;
  padding: 0.9rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1rem;
  color: var(--color-text-purple);
  transition: all 0.2s;
}

.tab-btn:hover {
  color: var(--color-primary);
}

.tab-active {
  color: var(--color-primary) !important;
  border-bottom: 2px solid var(--color-primary);
  font-weight: 600;
}

.upload-body {
  padding: 2rem;
  width: 100%;
}

.upload-placeholder {
  border: 2px dashed var(--color-border);
  border-radius: 12px;
  padding: 2.5rem 1rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-placeholder:hover, .upload-placeholder.dragging {
  border-color: var(--color-primary);
  background: rgba(168, 85, 247, 0.04);
}

.browse-link {
  color: var(--color-primary);
  text-decoration: underline;
  cursor: pointer;
}

.file-selected {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 500px;
  margin: 0 auto;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 1rem;
  width: 100%;
  background: var(--color-bg-filed);
  padding: 1rem;
  border-radius: 10px;
}

.stop-btn {
  background: rgba(248, 113, 113, 0.1);
  border: 1px solid var(--color-error);
  color: var(--color-error);
  padding: 0.7rem 2rem;
  border-radius: 8px;
  font-size: 1.1rem;
  cursor: pointer;
  transition: all 0.2s;
}

.stop-btn:hover {
  background: rgba(248, 113, 113, 0.2);
}


.feature-icon {
  font-size: 1.8rem;
}
</style>
