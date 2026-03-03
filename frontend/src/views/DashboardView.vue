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
      <div class="card-to-hover" v-for="a in analyses" :key="a.id">
        <div class="container-column">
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
        <a :href="`/analysis/${a.id}`" class="btn-primary">View Report →</a>
      </div>
    </div>
  </main>
</template>

<script setup>
const stats = [
  {icon: '📁', value: '0', label: 'Total Analyses'},
  {icon: '🔎', value: '0', label: 'Filler Words Found'},
  {icon: '⏸️', value: '0', label: 'Pauses Detected'},
  {icon: '✨', value: '0', label: 'Files Cleaned'},
]

// TODO: load from /api/analyses
const analyses = []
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
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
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
