const API = 'http://localhost:8080/api'

export function getToken() {
  return localStorage.getItem('banking_token')
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`

  const response = await fetch(`${API}${path}`, { ...options, headers })
  const body = await response.json().catch(() => ({}))
  if (!response.ok) throw new Error(body.detail || body.message || body.error || 'Request failed')
  return body
}

export const api = {
  register: data => request('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  login: data => request('/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  account: () => request('/account/me'),
  transactions: () => request('/transactions'),
  transfer: data => request('/transactions/transfer', { method: 'POST', body: JSON.stringify(data) })
}
