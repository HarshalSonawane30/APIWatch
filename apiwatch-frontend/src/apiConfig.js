const configuredApiBaseUrl = import.meta.env.VITE_API_BASE_URL

export const API_BASE_URL = (configuredApiBaseUrl || 'http://localhost:8081')
  .replace(/\/+$/, '')

export function apiUrl(path) {
  return `${API_BASE_URL}/${String(path).replace(/^\/+/, '')}`
}
