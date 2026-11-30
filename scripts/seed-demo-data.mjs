// Seeds demo data through the Gateway (node >= 18):  node scripts/seed-demo-data.mjs
const G = process.env.GATEWAY || 'http://localhost:8080'
const sleep = ms => new Promise(r => setTimeout(r, ms))

const { access_token } = await (await fetch(`${G}/auth/login`, {
  method: 'POST', headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: 'admin', password: 'admin123' }),
})).json()
const H = { 'Content-Type': 'application/json', Authorization: `Bearer ${access_token}` }
const post = async (path, body) => {
  const r = await fetch(G + path, { method: 'POST', headers: H, body: JSON.stringify(body) })
  const t = await r.text()
  if (!r.ok) throw new Error(`${path} -> ${r.status} ${t}`)
  return t
}
const get = async path => (await fetch(G + path, { headers: H })).json()

const existing = (await get('/customer-service/queries/customers')).map(c => c.email)
const customers = [
  { name: 'Youssef El Idrissi', address: 'Rue de Fès, Marrakech', email: 'youssef@mail.ma', phone: '0670112233' },
  { name: 'Imane Tazi', address: 'Quartier Maârif, Casablanca', email: 'imane.tazi@mail.ma', phone: '0655443322' },
  { name: 'Omar Chraibi', address: 'Hay Riad, Rabat', email: 'omar.chraibi@mail.ma', phone: '0611223344' },
]
for (const c of customers) if (!existing.includes(c.email)) await post('/customer-service/commands/customers', c)

const cats = await get('/inventory-service/queries/categories')
const catId = async (name, description) =>
  cats.find(c => c.name === name)?.id || post('/inventory-service/commands/categories', { name, description })
const info = await catId('Informatique', 'PC et accessoires')
const tel = await catId('Téléphonie', 'Smartphones et tablettes')
const acc = await catId('Accessoires', 'Souris, claviers, casques')
await sleep(1000)

const names = (await get('/inventory-service/queries/products')).map(p => p.name)
const products = [
  { name: 'Écran Dell 27"', price: 2400, quantity: 15, categoryId: info },
  { name: 'iPhone 16', price: 11990, quantity: 8, categoryId: tel },
  { name: 'Samsung Galaxy S25', price: 9500, quantity: 12, categoryId: tel },
  { name: 'Clavier mécanique', price: 1200, quantity: 0, categoryId: acc },
]
for (const p of products) if (!names.includes(p.name)) await post('/inventory-service/commands/products', p)
console.log('Demo data seeded.')
