<template>
  <main class="page">
    <a href="/dashboard" class="text-link-purple">{{t.backToDash}}</a>
    <div class="analysis-header">
      <div class="container-column" style="align-self: center; width: 100%">
        <h2 style="text-align: start; width: 100%">{{t.analysisReport}}</h2>
        <p style="text-align: start; width: 100%" class="text-1-1-rem">🎵 {{ filename }} · {{ duration }} · {{
            date
          }}</p>
      </div>
      <div class="container-column" style="width: 100%; max-width: 300px">
        <button class="btn-outline" style="width: 100%; font-size: 1rem"
                @click="downloadPdf">{{t.downloadPdf}}
        </button>
        <button
            v-if="!isCleaned"
            class="btn-primary"
            style="width:100%; font-size:1rem"
            :disabled="cleaningLoading"
            @click="cleanAudio">
          {{ cleaningLoading ? t.cleaning : t.cleanAudio }}
        </button>
        <button
            v-else
            class="btn-outline"
            style="width:100%; font-size:1rem"
            @click="downloadCleaned">
          {{t.downloadCleaned}}
        </button>

      </div>
    </div>

    <div class="container-row" style="width: 100%; max-width: 800px; margin-top: 1.5rem">
      <div class="card-column" style="width: 100%" v-for="m in metrics" :key="m.label">
        <p class="metric-value" :style="{ color: m.color }">{{ m.value }}</p>
        <p class="text-0-9-rem">{{ m.label }}</p>
      </div>
    </div>
    <div class="card-column" style="width:100%; margin-top:1.5rem">
      <h2 style="align-self:flex-start">{{t.listen}}</h2>
      <div class="container-row" style="width:100%; flex-wrap:wrap; gap:1.5rem">
        <div class="player-block">
          <p class="text-0-9-rem">{{t.original}}</p>
          <audio controls :src="originalAudioUrl" style="width:100%; margin-top:0.5rem"></audio>
        </div>
        <div class="player-block" v-if="isCleaned">
          <p class="text-0-9-rem">{{t.cleaned}}</p>
          <audio controls :src="cleanedAudioUrl" style="width:100%; margin-top:0.5rem"></audio>
        </div>
      </div>
    </div>

    <div class="container-row" style="margin-top: 1.5rem; align-items: stretch;">
      <div class="card-column">
        <h2>{{t.transcript}}</h2>
        <div class="transcript">
          <p>{{ transcript || t.noTranscript }}</p>
        </div>
      </div>

      <div class="card-column" style="max-width: 450px">
        <h2>{{t.fillerSection}}</h2>
        <div class="container-column" style="width: 100%; max-width: 180px">
          <div class="container-row" style="width: 100%; max-width: 180px" v-for="f in fillerWords" :key="f.word">
            <span class="filler-word">{{ f.word }}</span>
            <div class="filler-bar-wrap">
              <div class="filler-bar" :style="{ width: f.pct + '%' }"></div>
            </div>
            <span class="text-0-9-rem" style="color: var(--color-text-purple)">{{ f.count }}x</span>
          </div>
          <p v-if="fillerWords.length === 0" class="text-0-9-rem" style="color: var(--color-text-purple)">{{t.noFillers}}</p>
        </div>

        <h2 style="margin-top:1rem">{{t.recommendations}}</h2>
        <ul class="text-0-9-rem" style="color: var(--color-text-purple)">
          <li v-for="(r, i) in recommendations" :key="i">{{ r }}</li>
        </ul>
      </div>
    </div>
  </main>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import {useRoute} from 'vue-router'
import axios from 'axios'
import {useLocale} from '@/composables/useLocale.js'

const {t} = useLocale()
const route = useRoute()
const filename = ref('—')
const duration = ref('—')
const date = ref('—')
const transcript = ref('')
const fillerWords = ref([])
const recommendations = ref([])
const metricValues = ref({ fillers: '0', pauses: '0', duration: '0', repetitions: '0' })
const metrics = computed(() =>[
  {label: t.value.fillerWords, value: metricValues.value.fillers, color: '#c084fc'},
  {label: t.value.longPauses, value: metricValues.value.pauses, color: '#818cf8'},
  {label: t.value.speechDuration, value: metricValues.value.duration, color: '#34d399'},
  {label: t.value.repetitions, value: metricValues.value.repetitions, color: '#f59e0b'},
])
const isCleaned = ref(false)
const cleaningLoading = ref(false)
const originalAudioUrl = ref('')
const cleanedAudioUrl = ref('')
const audioId = route.params.id
const token = localStorage.getItem('token')

async function downloadPdf() {
  const res = await axios.get(`http://localhost:8080/api/audio/${route.params.id}/pdf`, {
    headers: {Authorization: `Bearer ${localStorage.getItem('token')}`},
    responseType: 'blob'
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = `report_${route.params.id}.pdf`
  a.click()
  URL.revokeObjectURL(url)
}

async function cleanAudio() {
  cleaningLoading.value = true
  try {
    await axios.get(`http://localhost:8080/api/audio/${audioId}/clean`, {
      headers: { Authorization: `Bearer ${token}` },
      responseType: 'blob'
    })
    isCleaned.value = true
    cleanedAudioUrl.value = `http://localhost:8080/api/audio/${audioId}/stream-cleaned`
  } finally {
    cleaningLoading.value = false
  }
}

async function downloadCleaned() {
  const res = await axios.get(`http://localhost:8080/api/audio/${audioId}/clean`, {
    headers: { Authorization: `Bearer ${token}` },
    responseType: 'blob'
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = `cleaned_audio.wav`
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/audio/${route.params.id}/report`, {
      headers: {Authorization: `Bearer ${localStorage.getItem('token')}`}
    })

    const data = res.data
    const report = data.reportJson ? JSON.parse(data.reportJson) : null

    isCleaned.value = data.cleaned
    originalAudioUrl.value = `http://localhost:8080/api/audio/${audioId}/stream`
    if (data.cleaned) {
      cleanedAudioUrl.value = `http://localhost:8080/api/audio/${audioId}/stream-cleaned`
    }

    filename.value = data.originalFilename
    date.value = new Date(data.createdAt).toLocaleDateString('en-US', {month: 'short', day: 'numeric', year: 'numeric'})
    transcript.value = report?.transcript || 'No transcript available'

    if (report) {
      duration.value = report.pauses?.total_duration
          ? `${Math.floor(report.pauses.total_duration / 60)}:${Math.floor(report.pauses.total_duration % 60).toString().padStart(2, '0')}`
          : '—'

      metricValues.value.fillers = report.fillers?.total ?? '—'
      metricValues.value.pauses = report.pauses?.long_pauses_count ?? '—'
      metricValues.value.duration = report.pauses?.speech_duration ? report.pauses.speech_duration + 's' : '—'
      metricValues.value.repetitions = report.repetitions?.count ?? '—'

      recommendations.value = report.recommendations || []

      const maxCount = Math.max(...Object.values(report.fillers?.found || {}), 1)
      fillerWords.value = Object.entries(report.fillers?.found || {}).map(([word, count]) => ({
        word,
        count,
        pct: Math.round((count / maxCount) * 100)
      }))
    }
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.analysis-header {
  display: flex;
  justify-content: space-between;
  flex-direction: row;
  width: 100%;
  gap: 1rem;
  margin-top: 1rem;
}

.metric-value {
  font-size: 1.8rem;
  font-weight: 700;
}

.transcript {
  background: var(--color-bg-filed);
  border-radius: 8px;
  padding: 1rem;
  min-height: 200px;
  color: var(--color-text);
  line-height: 1.7;
  font-size: 0.95rem;
}

.filler-word {
  color: var(--color-primary);
  font-weight: 600;
  width: 60px;
}

.filler-bar-wrap {
  background: var(--color-bg-filed);
  border-radius: 4px;
  height: 8px;
  width: 100%;
  max-width: 90px;
}

.filler-bar {
  background: linear-gradient(90deg, var(--purple-hot), var(--purple-cold));
  height: 8px;
  border-radius: 4px;
}

.card-column ul {
  list-style-position: inside;
  padding-left: 0;
}

.player-block {
  flex: 1;
  min-width: 250px;
  background: var(--color-bg-filed);
  border-radius: 10px;
  padding: 1rem;
}


</style>
