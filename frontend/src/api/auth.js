import axios from 'axios'

const api = axios.create({
baseURL: 'http://localhost:8080',
})

export async function registerUser(data) {
const res = await api.post('/api/auth/register', data)
return res.data
}

export async function loginUser(data) {
const res = await api.post('/api/auth/login', data)
return res.data
}
