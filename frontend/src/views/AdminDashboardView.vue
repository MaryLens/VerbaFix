<template>
  <main class="page">

    <div class="dash-header" style="display:flex; justify-content:space-between; align-items:flex-start; width:100%">
      <div>
        <h2>{{ t.adminDashboard }}</h2>
        <p class="text-1-1-rem">{{ t.adminDashboardDesc }}</p>
      </div>
    </div>

    <div class="container-row" style="margin-top:1.5rem; align-self:flex-start; gap:0.5rem">
      <button :class="tab === 'users'   ? 'btn-primary' : 'btn-outline'" @click="tab = 'users'">👥 {{ t.users }}</button>
      <button :class="tab === 'fillers' ? 'btn-primary' : 'btn-outline'" @click="tab = 'fillers'">🗣 {{ t.fillerWords }}</button>
      <button :class="tab === 'stats'   ? 'btn-primary' : 'btn-outline'" @click="tab = 'stats'">📊 {{ t.statistics }}</button>
    </div>

    <!-- STATS TAB -->
    <div v-if="tab === 'stats'" style="width:100%; margin-top:1.5rem">
      <div class="stats-grid">
        <div class="stat-card" v-for="s in adminStats" :key="s.label">
          <span class="stat-icon-big">{{ s.icon }}</span>
          <p class="stat-big-value">{{ s.value }}</p>
          <p class="stat-label">{{ s.label }}</p>
        </div>
      </div>
      <div class="card-to-hover" style="margin-top:1.5rem">
        <h3 style="margin-bottom:1.2rem">📈 {{ t.monthlyActivity }}</h3>
        <div class="chart-bars">
          <div class="chart-item" v-for="b in chartData" :key="b.label">
            <div class="bar-wrap">
              <div class="bar-fill" :style="{ height: b.pct + '%', background: b.color }"></div>
            </div>
            <p class="bar-value">{{ b.value }}</p>
            <p class="bar-label">{{ b.label }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- USERS TAB -->
    <div v-if="tab === 'users'" style="width:100%; margin-top:1.5rem">
      <div v-if="users.length === 0" class="card-row" style="border: 2px dashed var(--color-border)">
        <p style="margin: 1rem auto">{{ t.noUsers }}</p>
      </div>
      <div v-else class="card-to-hover" style="width:100%">
        <table class="admin-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>{{ t.username }}</th>
            <th>Email</th>
            <th>{{ t.roleLabel }}</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="u in users" :key="u.id">
            <td class="text-0-9-rem">{{ u.id }}</td>
            <td>{{ u.username }}</td>
            <td class="text-0-9-rem">{{ u.email }}</td>
            <td><span class="role-badge">{{ u.roles?.join(', ') || 'USER' }}</span></td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- FILLERS TAB -->
    <div v-if="tab === 'fillers'" style="width:100%; margin-top:1.5rem">
      <div class="card-to-hover" style="margin-bottom:1.5rem">
        <h3 style="margin-bottom:1rem">{{ t.addFillerWord }}</h3>
        <div class="container-row" style="flex-wrap:wrap; align-items:flex-end; gap:1rem">
          <div class="field" style="flex:1; min-width:160px">
            <label>{{ t.wordLabel }}</label>
            <input v-model="newWord.word" :placeholder="t.wordPlaceholder" />
          </div>
          <div class="field" style="min-width:120px">
            <label>{{ t.languageLabel }}</label>
            <select v-model="newWord.language" class="admin-select">
              <option value="ru">🇷🇺 Russian</option>
              <option value="en">🇬🇧 English</option>
            </select>
          </div>
          <button class="btn-primary btn-form" style="margin-top:0" @click="addWord"
                  :disabled="!newWord.word.trim()">
            {{ t.addBtn }}
          </button>
        </div>
        <p v-if="addError" class="error-msg" style="margin-top:0.5rem">{{ t.failedAdd }}</p>
      </div>

      <div v-if="fillerWords.length === 0" class="card-row" style="border: 2px dashed var(--color-border)">
        <p style="margin: 1rem auto">{{ t.noFillerWords }}</p>
      </div>
      <div v-else class="card-to-hover" style="width:100%">
        <table class="admin-table">
          <thead>
          <tr>
            <th>{{ t.wordLabel }}</th>
            <th>{{ t.languageLabel }}</th>
            <th>{{ t.activeLabel }}</th>
            <th>{{ t.actionsLabel }}</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="w in fillerWords" :key="w.id">
            <td><span class="filler-chip">{{ w.word }}</span></td>
            <td class="text-0-9-rem">{{ w.language === 'ru' ? '🇷🇺 Russian' : '🇬🇧 English' }}</td>
            <td>
              <button class="toggle-btn" @click="toggleWord(w.id)">
                {{ w.active ? t.active : t.inactive }}
              </button>
            </td>
            <td>
              <button class="del-btn" @click="deleteWord(w.id)">{{ t.deleteBtn }}</button>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

  </main>
</template>


<script setup>
import { computed, ref, onMounted } from 'vue'
import axios from 'axios'
import {useLocale} from '@/composables/useLocale.js'

const statsData = ref({})
const {t} = useLocale()
const tab = ref('users')
const users = ref([])
const fillerWords = ref([])
const newWord = ref({ word: '', language: 'en' })
const addError = ref('')
const adminStats = computed(() => [
  { icon: '👥', value: statsData.value.totalUsers ?? '—',        label: t.value.totalUsers },
  { icon: '🎵', value: statsData.value.totalAudios ?? '—',       label: t.value.totalAudios },
  { icon: '🆕', value: statsData.value.newUsersThisMonth ?? '—', label: t.value.newUsersMonth },
  { icon: '📈', value: statsData.value.newAudiosThisMonth ?? '—',label: t.value.newAudiosMonth },
  { icon: '✨', value: statsData.value.totalCleaned ?? '—',      label: t.value.totalCleaned },
])

const chartData = computed(() => {
  const d = statsData.value
  const max = Math.max(d.totalUsers, d.totalAudios, d.newUsersThisMonth, d.newAudiosThisMonth, 1)
  return [
    { label: t.value.totalUsers,    value: d.totalUsers ?? 0,         pct: Math.round((d.totalUsers / max) * 100),    color: '#c084fc' },
    { label: t.value.totalAudios,   value: d.totalAudios ?? 0,        pct: Math.round((d.totalAudios / max) * 100),   color: '#818cf8' },
    { label: t.value.newUsersMonth, value: d.newUsersThisMonth ?? 0,  pct: Math.round((d.newUsersThisMonth / max) * 100), color: '#34d399' },
    { label: t.value.newAudiosMonth,value: d.newAudiosThisMonth ?? 0, pct: Math.round((d.newAudiosThisMonth / max) * 100), color: '#f59e0b' },
    { label: t.value.totalCleaned,  value: d.totalCleaned ?? 0,       pct: Math.round((d.totalCleaned / max) * 100),  color: '#f472b6' },
  ]
})

function headers() {
  return { Authorization: `Bearer ${localStorage.getItem('token')}` }
}

onMounted(() => {
  loadUsers()
  loadFillerWords()
})

async function loadUsers() {
  try {
    const res = await axios.get('http://localhost:8080/api/admin/users', { headers: headers() })
    users.value = res.data
  } catch (e) { console.error(e) }
}

async function loadFillerWords() {
  try {
    const res = await axios.get('http://localhost:8080/api/admin/filler-words', { headers: headers() })
    fillerWords.value = res.data
  } catch (e) { console.error(e) }
}

async function addWord() {
  addError.value = ''
  if (!newWord.value.word.trim()) return
  try {
    await axios.post('http://localhost:8080/api/admin/filler-words', newWord.value, { headers: headers() })
    newWord.value = { word: '', language: 'en' }
    loadFillerWords()
  } catch (e) {
    addError.value = 'Failed to add word'
  }
}

async function toggleWord(id) {
  await axios.put(`http://localhost:8080/api/admin/filler-words/${id}/toggle`, {}, { headers: headers() })
  loadFillerWords()
}

async function deleteWord(id) {
  await axios.delete(`http://localhost:8080/api/admin/filler-words/${id}`, { headers: headers() })
  loadFillerWords()
}
async function loadStats() {
  try {
    const res = await axios.get('http://localhost:8080/api/admin/stats', { headers: headers() })
    statsData.value = res.data
  } catch (e) { console.error(e) }
}

onMounted(() => {
  loadUsers()
  loadFillerWords()
  loadStats()
})

</script>

<style scoped>
.admin-table {
  width: 100%;
  border-collapse: collapse;
}
.admin-table th {
  text-align: left;
  padding: 0.7rem 1rem;
  color: var(--color-text-purple);
  font-size: 0.85rem;
  font-weight: 600;
  border-bottom: 1px solid var(--color-border);
}
.admin-table td {
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--color-border);
  color: var(--color-text-soft);
  font-size: 0.95rem;
}
.admin-table tr:last-child td {
  border-bottom: none;
}
.admin-table tr:hover td {
  background: rgba(124, 58, 237, 0.05);
}

.role-badge {
  background: var(--color-bg-filed);
  color: var(--purple-hot);
  padding: 0.2rem 0.7rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.filler-chip {
  background: var(--color-bg-filed);
  color: var(--color-primary);
  padding: 0.2rem 0.7rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.toggle-btn {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.85rem;
  color: var(--color-text-soft);
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  transition: background 0.2s;
}
.toggle-btn:hover {
  background: var(--color-bg-filed);
}

.del-btn {
  background: none;
  border: 1px solid transparent;
  cursor: pointer;
  font-size: 0.85rem;
  color: var(--color-error);
  padding: 0.2rem 0.7rem;
  border-radius: 6px;
  transition: all 0.2s;
}
.del-btn:hover {
  border-color: var(--color-error);
  background: rgba(248, 113, 113, 0.08);
}

.admin-select {
  background: var(--color-bg-filed);
  border: 1px solid var(--color-primary);
  border-radius: 8px;
  padding: 0.7rem 0.9rem;
  color: var(--color-text);
  font-size: 0.9rem;
  outline: none;
  cursor: pointer;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 1rem;
  width: 100%;
}

.stat-card {
  background: var(--color-bg-filed);
  border-radius: 12px;
  padding: 1.2rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.4rem;
}

.stat-icon-big { font-size: 1.8rem; }

.stat-big-value {
  font-size: 2rem;
  font-weight: 700;
  color: var(--color-primary);
}

.stat-label {
  font-size: 0.8rem;
  color: var(--color-text-purple);
  text-align: center;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  gap: 1.5rem;
  height: 160px;
  padding: 0 1rem;
}

.chart-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  height: 100%;
}

.bar-wrap {
  flex: 1;
  width: 100%;
  display: flex;
  align-items: flex-end;
}

.bar-fill {
  width: 100%;
  border-radius: 6px 6px 0 0;
  min-height: 4px;
  transition: height 0.4s ease;
}

.bar-value {
  font-size: 0.9rem;
  font-weight: 700;
  color: var(--color-text);
  margin-top: 0.4rem;
}

.bar-label {
  font-size: 0.7rem;
  color: var(--color-text-purple);
  text-align: center;
  margin-top: 0.2rem;
}

</style>
