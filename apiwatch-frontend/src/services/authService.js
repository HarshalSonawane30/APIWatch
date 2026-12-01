import api from './api.js'

export async function login(email, password) {
  const response = await api.post('/api/auth/login', { email, password })
  if (response.data.accessToken) {
    localStorage.setItem('accessToken', response.data.accessToken)
  }
  return response.data
}

export async function register(request) {
  const response = await api.post('/api/users/register', request)
  return response.data
}

export function logout() {
  localStorage.removeItem('accessToken')
}
