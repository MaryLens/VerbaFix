<template>
  <main class="page">

    <div class="dash-header" style="display:flex; justify-content:space-between; align-items:flex-start; width:100%">
      <div>
        <h2>Admin Dashboard</h2>
        <p class="text-1-1-rem">Manage users and filler words</p>
      </div>
    </div>

    <!-- Tabs -->
    <div class="container-row" style="margin-top:1.5rem; align-self:flex-start; gap:0.5rem">
      <button :class="tab === 'users' ? 'btn-primary' : 'btn-outline'" @click="tab = 'users'">👥 Users</button>
      <button :class="tab === 'fillers' ? 'btn-primary' : 'btn-outline'" @click="tab = 'fillers'">🗣 Filler Words</button>
    </div>

    <!-- USERS TAB -->
    <div v-if="tab === 'users'" style="width:100%; margin-top:1.5rem">
      <div v-if="users.length === 0" class="card-row" style="border: 2px dashed var(--color-border)">
        <p style="margin: 1rem auto">No users found</p>
      </div>
      <div v-else class="card-to-hover" style="width:100%">
        <table class="admin-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>Username</th>
            <th>Email</th>
            <th>Role</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="u in users" :key="u.id">
            <td class="text-0-9-rem">{{ u.id }}</td>
            <td>{{ u.username }}</td>
            <td class="text-0-9-rem">{{ u.email }}</td>
            <td>
              <span class="role-badge">{{ u.roles?.join(', ') || 'USER' }}</span>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="tab === 'fillers'" style="width:100%; margin-top:1.5rem">

      <div class="card-to-hover" style="margin-bottom:1.5rem">
        <h3 style="margin-bottom:1rem">Add Filler Word</h3>
        <div class="container-row" style="flex-wrap:wrap; align-items:flex-end; gap:1rem">
          <div class="field" style="flex:1; min-width:160px">
            <label>Word</label>
            <input v-model="newWord.word" placeholder="e.g. basically" />
          </div>
          <div class="field" style="min-width:120px">
            <label>Language</label>
            <select v-model="newWord.language" class="admin-select">
              <option value="ru">🇷🇺 Russian</option>
              <option value="en">🇬🇧 English</option>
            </select>
          </div>
          <button class="btn-primary btn-form" style="margin-top:0" @click="addWord"
                  :disabled="!newWord.word.trim()">
            + Add
          </button>
        </div>
        <p v-if="addError" class="error-msg" style="margin-top:0.5rem">{{ addError }}</p>
      </div>

      <div v-if="fillerWords.length === 0" class="card-row" style="border: 2px dashed var(--color-border)">
        <p style="margin: 1rem auto">No filler words yet. Add your first one above!</p>
      </div>
      <div v-else class="card-to-hover" style="width:100%">
        <table class="admin-table">
          <thead>
          <tr>
            <th>Word</th>
            <th>Language</th>
            <th>Active</th>
            <th>Actions</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="w in fillerWords" :key="w.id">
            <td><span class="filler-chip">{{ w.word }}</span></td>
            <td class="text-0-9-rem">{{ w.language === 'ru' ? '🇷🇺 Russian' : '🇬🇧 English' }}</td>
            <td>
              <button class="toggle-btn" @click="toggleWord(w.id)">
                {{ w.active ? '✅ Active' : '❌ Inactive' }}
              </button>
            </td>
            <td>
              <button class="del-btn" @click="deleteWord(w.id)">🗑 Delete</button>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>

  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const tab = ref('users')
const users = ref([])
const fillerWords = ref([])
const newWord = ref({ word: '', language: 'en' })
const addError = ref('')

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
</style>
