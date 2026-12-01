import api from './api.js'

export async function getDashboard() {
  const response = await api.get('/api/monitoring/dashboard')
  return response.data
}

export async function getApiHealth() {
  const response = await api.get('/api/monitoring/health')
  return response.data
}

export async function getApiHistory(apiId) {
  const response = await api.get(`/api/monitoring/${apiId}/history`)
  return response.data
}
