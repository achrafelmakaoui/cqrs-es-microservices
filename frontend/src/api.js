// Every call goes through the Spring Cloud Gateway (proxied under /api).
const BASE = '/api'

export const auth = {
  get token() { return localStorage.getItem('token') },
  get user() { return JSON.parse(localStorage.getItem('user') || 'null') },
  isAdmin() { return (auth.user?.scope || '').split(' ').includes('ADMIN') },
  save(data) {
    localStorage.setItem('token', data.access_token)
    localStorage.setItem('user', JSON.stringify({ username: data.username, scope: data.scope }))
  },
  logout() { localStorage.removeItem('token'); localStorage.removeItem('user') },
}

async function request(method, path, body) {
  const headers = { 'Content-Type': 'application/json' }
  if (auth.token) headers.Authorization = `Bearer ${auth.token}`
  const res = await fetch(BASE + path, { method, headers, body: body ? JSON.stringify(body) : undefined })
  if (res.status === 401) {
    auth.logout()
    window.location.href = '/login'
    throw new Error('Session expirée')
  }
  const text = await res.text()
  let data = text
  try { data = text ? JSON.parse(text) : null } catch { /* plain text (ids) */ }
  if (!res.ok) throw new Error(data?.error || (res.status === 403 ? 'Accès refusé (rôle ADMIN requis)' : `Erreur ${res.status}`))
  return data
}

export const api = {
  login: (username, password) => request('POST', '/auth/login', { username, password }),
  // customers
  customers: () => request('GET', '/customer-service/queries/customers'),
  createCustomer: c => request('POST', '/customer-service/commands/customers', c),
  updateCustomer: (id, c) => request('PUT', `/customer-service/commands/customers/${id}`, c),
  customerEvents: id => request('GET', `/customer-service/commands/customers/events/${id}`),
  // inventory
  categories: () => request('GET', '/inventory-service/queries/categories'),
  createCategory: c => request('POST', '/inventory-service/commands/categories', c),
  products: () => request('GET', '/inventory-service/queries/products'),
  createProduct: p => request('POST', '/inventory-service/commands/products', p),
  updateProduct: (id, p) => request('PUT', `/inventory-service/commands/products/${id}`, p),
  productStatus: (id, status) => request('PUT', `/inventory-service/commands/products/${id}/status`, { status }),
  productEvents: id => request('GET', `/inventory-service/commands/events/${id}`),
  // orders
  orders: () => request('GET', '/order-service/queries/orders'),
  createOrder: o => request('POST', '/order-service/commands/orders', o),
  orderStatus: (id, status) => request('PUT', `/order-service/commands/orders/${id}/status`, { status }),
  orderEvents: id => request('GET', `/order-service/commands/orders/events/${id}`),
  // analytics
  windows: (seconds = 60) => request('GET', `/analytics-service/analytics/windows?seconds=${seconds}`),
}
