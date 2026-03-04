<template>
  <main class="page">
    <a href="/dashboard" class="text-link-purple">← Back to Dashboard</a>

    <div class="analysis-header">
      <div>
        <h1>Analysis Report</h1>
        <p class="file-meta">🎵 {{ filename }} · {{ duration }} · {{ date }}</p>
      </div>
      <div class="action-btns">
        <button class="btn-outline">⬇ Download PDF</button>
        <button class="btn-purple">✨ Clean Audio</button>
      </div>
    </div>

    <div class="metrics-grid">
      <div class="metric-card" v-for="m in metrics" :key="m.label">
        <p class="metric-value" :style="{ color: m.color }">{{ m.value }}</p>
        <p class="metric-label">{{ m.label }}</p>
      </div>
    </div>

    <div class="two-col">
      <div class="report-card">
        <h2>📝 Transcript</h2>
        <div class="transcript">
          <p>{{ transcript || 'Transcript will appear here after analysis...' }}</p>
        </div>
      </div>

      <div class="report-card">
        <h2>🔎 Filler Words</h2>
        <div class="filler-list">
          <div class="filler-item" v-for="f in fillerWords" :key="f.word">
            <span class="filler-word">{{ f.word }}</span>
            <div class="filler-bar-wrap">
              <div class="filler-bar" :style="{ width: f.pct + '%' }"></div>
            </div>
            <span class="filler-count">{{ f.count }}x</span>
          </div>
          <p v-if="fillerWords.length === 0" class="placeholder-text">No filler words detected yet</p>
        </div>

        <h2 style="margin-top:1.5rem">💡 Recommendations</h2>
        <ul class="recs">
          <li v-for="(r, i) in recommendations" :key="i">{{ r }}</li>
        </ul>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const filename = ref('—')
const duration = ref('—')
const date = ref('—')
const transcript = ref('')
const fillerWords = ref([])
const recommendations = ref([])
const metrics = ref([
  { label: 'Filler Words', value: '—', color: '#c084fc' },
  { label: 'Long Pauses', value: '—', color: '#818cf8' },
  { label: 'Speech Duration', value: '—', color: '#34d399' },
  { label: 'Repetitions', value: '—', color: '#f59e0b' },
])

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/audio/${route.params.id}/report`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })

    const data = res.data
    const report = data.reportJson ? JSON.parse(data.reportJson) : null

    filename.value = data.originalFilename
    date.value = new Date(data.createdAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
    transcript.value = report?.transcript || 'No transcript available'

    if (report) {
      duration.value = report.pauses?.total_duration
          ? `${Math.floor(report.pauses.total_duration / 60)}:${Math.floor(report.pauses.total_duration % 60).toString().padStart(2, '0')}`
          : '—'

      metrics.value[0].value = report.fillers?.total ?? '—'
      metrics.value[1].value = report.pauses?.long_pauses_count ?? '—'
      metrics.value[2].value = report.pauses?.speech_duration ? report.pauses.speech_duration + 's' : '—'
      metrics.value[3].value = report.repetitions?.count ?? '—'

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
.analysis { max-width: 1100px; margin: 0 auto; padding: 2rem; }
.back-link { margin-bottom: 1.5rem; }
.back-link a { color: #9370b8; text-decoration: none; }
.back-link a:hover { color: #a855f7; }

.analysis-header { display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 1rem; margin-bottom: 2rem; }
h1 { font-size: 2rem; font-weight: 800; color: #e8e0f5; }
.file-meta { color: #9370b8; margin-top: 0.3rem; }
.action-btns { display: flex; gap: 0.8rem; flex-wrap: wrap; }
.btn-outline {
  background: transparent;
  border: 1px solid #6d28d9;
  color: #c4b5d9;
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: border-color 0.2s;
}
.btn-outline:hover { border-color: #a855f7; color: #a855f7; }
.btn-purple {
  background: linear-gradient(135deg, #7c3aed, #6d28d9);
  color: white;
  border: none;
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: opacity 0.2s;
}
.btn-purple:hover { opacity: 0.9; }

.metrics-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1rem; margin-bottom: 2rem; }
.metric-card {
  background: rgba(30, 15, 60, 0.7);
  border: 1px solid #3b1f6e;
  border-radius: 12px;
  padding: 1.2rem;
  text-align: center;
}
.metric-value { font-size: 1.8rem; font-weight: 700; }
.metric-label { color: #9370b8; font-size: 0.85rem; margin-top: 0.3rem; }

.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 1.5rem; }
@media (max-width: 768px) { .two-col { grid-template-columns: 1fr; } }

.report-card {
  background: rgba(30, 15, 60, 0.7);
  border: 1px solid #3b1f6e;
  border-radius: 12px;
  padding: 1.5rem;
}
.report-card h2 { font-size: 1.1rem; color: #d8b4fe; margin-bottom: 1rem; }
.transcript {
  background: rgba(0,0,0,0.2);
  border-radius: 8px;
  padding: 1rem;
  min-height: 200px;
  color: #c4b5d9;
  line-height: 1.7;
  font-size: 0.95rem;
}
.placeholder-text { color: #6b5a8a; font-style: italic; }

.filler-item { display: flex; align-items: center; gap: 0.8rem; margin-bottom: 0.7rem; }
.filler-word { color: #c084fc; font-weight: 600; width: 60px; }
.filler-bar-wrap { flex: 1; background: rgba(109,40,217,0.15); border-radius: 4px; height: 8px; }
.filler-bar { background: linear-gradient(90deg, #7c3aed, #a855f7); height: 8px; border-radius: 4px; }
.filler-count { color: #9370b8; font-size: 0.85rem; width: 30px; text-align: right; }

.recs { color: #9370b8; font-size: 0.9rem; line-height: 1.8; padding-left: 1.2rem; }
.recs li::marker { color: #7c3aed; }
</style>
