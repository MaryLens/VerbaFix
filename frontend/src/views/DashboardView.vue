<template>
  <main class="page">
    <div class="dash-header">
      <div>
        <h2>My Dashboard</h2>
        <p class="text-1-1-rem">Manage and review your speech analyses</p>
      </div>
      <a href="/" class="btn-primary">+ New Analysis</a>
    </div>

    <div class="stats-row">
      <div class="card-row" v-for="s in stats" :key="s.label">
        <span class="stat-icon">{{ s.icon }}</span>
        <div>
          <h2>{{ s.value }}</h2>
          <p class="text-1-1-rem">{{ s.label }}</p>
        </div>
      </div>
    </div>

    <h2 style="margin-top: 2rem">Recent Analyses</h2>

    <div v-if="analyses.length === 0" class="card-row"
         style="border: 2px dashed var(--color-border); margin-top: 1.5rem">
      <p class="login-signup-footer" style="margin: 20px">🎙️ No analyses yet. Upload your first file on the <a href="/"
         style="color: var(--color-primary)">Homepage</a>!</p>
    </div>

    <div v-else class="analyses-list">
      <div class="card-column" v-for="a in analyses" :key="a.id">
        <div class="container-row">
          <span class="analysis-icon">🎵</span>
          <div>
            <p class="text-1-1-rem">{{ a.filename }}</p>
            <p class="text-1-1-rem">{{ a.date }} · {{ a.duration }}</p>
          </div>
        </div>
        <div class="container-row">
          <span class="badge filler">{{ a.fillers }} fillers</span>
          <span class="badge pause">{{ a.pauses }} pauses</span>
        </div>
        <a :href="`/analysis/${a.id}`" class="btn-primary" style="max-width: 300px; width: 100%">View Report →</a>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const analyses = ref([])
const stats = ref([
  { icon: '📁', value: '0', label: 'Total Analyses' },
  { icon: '🔎', value: '0', label: 'Filler Words Found' },
  { icon: '⏸️', value: '0', label: 'Pauses Detected' },
  { icon: '✨', value: '0', label: 'Files Cleaned' },
])

onMounted(async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/audio/my', {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })

    analyses.value = res.data.map(r => {
      const report = r.reportJson ? JSON.parse(r.reportJson) : null
      return {
        id: r.id,
        filename: r.originalFilename,
        date: new Date(r.createdAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' }),
        duration: report?.pauses?.total_duration ? formatDuration(report.pauses.total_duration) : '—',
        fillers: report?.fillers?.total ?? '—',
        pauses: report?.pauses?.long_pauses_count ?? '—',
        status: r.status
      }
    })

    const total = analyses.value.length
    const totalFillers = analyses.value.reduce((sum, a) => sum + (Number(a.fillers) || 0), 0)
    const totalPauses = analyses.value.reduce((sum, a) => sum + (Number(a.pauses) || 0), 0)
    const cleaned = 0

    stats.value[0].value = total
    stats.value[1].value = totalFillers
    stats.value[2].value = totalPauses
    stats.value[3].value = cleaned

  } catch (e) {
    console.error(e)
  }
})

function formatDuration(seconds) {
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

</script>

<style scoped>
.dash-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  width: 100%;
}

.stats-row {
  margin-top: 2rem;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 1rem;
  width: 100%;
}

.stat-icon {
  font-size: 2rem;
}

.analyses-list {
  margin-top: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  width: 100%;
}

.analysis-icon {
  font-size: 1.5rem;
}

.badge {
  padding: 0.25rem 0.7rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.filler {
  background: var(--color-bg-filed);
  color: var(--color-primary);
}

.pause {
  background: var(--color-bg-filed);
  color: var(--color-primary);
}
</style>
