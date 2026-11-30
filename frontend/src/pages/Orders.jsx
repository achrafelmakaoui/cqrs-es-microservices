import { useEffect, useState } from 'react'
import { api } from '../api'

const NEXT = {
  CREATED: ['ACTIVATED', 'CANCELLED'],
  ACTIVATED: ['IN_PREPARATION', 'CANCELLED'],
  IN_PREPARATION: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['DELIVERED'],
  DELIVERED: [], CANCELLED: [],
}
const LABEL = {
  CREATED: 'Créée', ACTIVATED: 'Activée', CANCELLED: 'Abandonnée',
  IN_PREPARATION: 'En préparation', SHIPPED: 'Expédiée', DELIVERED: 'Livrée',
}
const inDays = d => new Date(Date.now() + d * 864e5).toISOString().slice(0, 10)

export default function Orders() {
  const [orders, setOrders] = useState([])
  const [customers, setCustomers] = useState([])
  const [products, setProducts] = useState([])
  const [form, setForm] = useState({ customerId: '', deliveryDate: inDays(3), deliveryAddress: '' })
  const [lines, setLines] = useState([{ productId: '', quantity: 1, discount: 0 }])
  const [msg, setMsg] = useState(null)
  const [busy, setBusy] = useState(false)

  const load = () => Promise.all([api.orders(), api.customers(), api.products()])
    .then(([o, c, p]) => { setOrders(o); setCustomers(c); setProducts(p) })
    .catch(e => setMsg({ err: e.message }))
  useEffect(() => { load() }, [])

  const customerName = id => customers.find(c => c.id === id)?.name || id.slice(0, 8)
  const buildLines = ls => ls.filter(l => l.productId).map(l => {
    const p = products.find(x => x.id === l.productId)
    return { productId: p.id, productName: p.name, unitPrice: p.price, quantity: +l.quantity, discount: +l.discount }
  })

  async function submit(e) {
    e.preventDefault()
    try {
      const c = customers.find(x => x.id === form.customerId)
      await api.createOrder({ ...form, deliveryAddress: form.deliveryAddress || c?.address, lines: buildLines(lines) })
      setMsg({ ok: 'CreateOrderCommand envoyée — OrderCreatedEvent publié sur Kafka' })
      setLines([{ productId: '', quantity: 1, discount: 0 }])
      setTimeout(load, 600)
    } catch (err) { setMsg({ err: err.message }) }
  }

  // Generates random orders to feed the Kafka Streams analytics
  async function simulate() {
    if (!customers.length || !products.length) return setMsg({ err: 'Créez au moins un client et un produit' })
    setBusy(true)
    const pick = a => a[Math.floor(Math.random() * a.length)]
    try {
      for (let i = 0; i < 15; i++) {
        const c = pick(customers)
        const ls = Array.from({ length: 1 + Math.floor(Math.random() * 3) }, () => ({
          productId: pick(products).id, quantity: 1 + Math.floor(Math.random() * 4), discount: pick([0, 0, 5, 10]),
        }))
        await api.createOrder({ customerId: c.id, deliveryDate: inDays(5), deliveryAddress: c.address, lines: buildLines(ls) })
        await new Promise(r => setTimeout(r, 300 + Math.random() * 700))
      }
      setMsg({ ok: '15 commandes simulées — voir le tableau de bord' })
      load()
    } catch (err) { setMsg({ err: err.message }) } finally { setBusy(false) }
  }

  const changeStatus = async (id, status) => {
    try { await api.orderStatus(id, status); setMsg({ ok: `ChangeOrderStatusCommand → ${LABEL[status]}` }); setTimeout(load, 600) }
    catch (e) { setMsg({ err: e.message }) }
  }

  const setLine = (i, k, v) => setLines(lines.map((l, j) => (j === i ? { ...l, [k]: v } : l)))

  return (
    <>
      <header className="page-header">
        <h2>Commandes</h2>
        <p className="muted">order-service · cycle de vie Créée → Activée → En préparation → Expédiée → Livrée</p>
      </header>
      {msg?.ok && <div className="success">{msg.ok}</div>}
      {msg?.err && <div className="alert">{msg.err}</div>}
      <div className="grid-side">
        <form className="card form" onSubmit={submit}>
          <h3>Nouvelle commande</h3>
          <label>Client
            <select value={form.customerId} onChange={e => setForm({ ...form, customerId: e.target.value })} required>
              <option value="">— choisir —</option>
              {customers.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </label>
          <div className="row">
            <label>Livraison<input type="date" value={form.deliveryDate} onChange={e => setForm({ ...form, deliveryDate: e.target.value })} /></label>
          </div>
          <label>Adresse de livraison<input placeholder="(adresse du client par défaut)" value={form.deliveryAddress} onChange={e => setForm({ ...form, deliveryAddress: e.target.value })} /></label>
          <h4>Lignes de commande</h4>
          {lines.map((l, i) => (
            <div className="row line" key={i}>
              <select value={l.productId} onChange={e => setLine(i, 'productId', e.target.value)} required>
                <option value="">Produit…</option>
                {products.filter(p => p.status === 'DISPONIBLE').map(p => <option key={p.id} value={p.id}>{p.name} ({p.price} MAD)</option>)}
              </select>
              <input type="number" min="1" title="Quantité" value={l.quantity} onChange={e => setLine(i, 'quantity', e.target.value)} />
              <input type="number" min="0" max="100" title="Remise %" value={l.discount} onChange={e => setLine(i, 'discount', e.target.value)} />
            </div>
          ))}
          <div className="row">
            <button type="button" className="ghost" onClick={() => setLines([...lines, { productId: '', quantity: 1, discount: 0 }])}>+ Ligne</button>
            <button>Passer la commande</button>
          </div>
          <hr />
          <button type="button" className="secondary" disabled={busy} onClick={simulate}>
            {busy ? 'Simulation en cours…' : '⚡ Simuler 15 commandes (analytics)'}
          </button>
        </form>
        <div className="card">
          <h3>Commandes ({orders.length})</h3>
          <table>
            <thead><tr><th>Commande</th><th>Client</th><th>Date</th><th>Livraison</th><th>Lignes</th><th>Total</th><th>Statut</th><th>Action</th></tr></thead>
            <tbody>
              {orders.map(o => (
                <tr key={o.id}>
                  <td className="id">{o.id.slice(0, 8)}</td>
                  <td>{customerName(o.customerId)}</td>
                  <td>{o.orderDate}</td>
                  <td>{o.deliveryDate}<div className="id">{o.deliveryAddress}</div></td>
                  <td>{o.lines.map(l => <div key={l.id} className="small">{l.quantity}× {l.productName}{l.discount ? ` (-${l.discount}%)` : ''}</div>)}</td>
                  <td><strong>{o.total.toFixed(2)}</strong></td>
                  <td><span className={`badge ${o.status}`}>{LABEL[o.status]}</span></td>
                  <td className="actions">{NEXT[o.status].map(s => (
                    <button key={s} className={`small ${s === 'CANCELLED' ? 'danger' : 'ghost'}`} onClick={() => changeStatus(o.id, s)}>{LABEL[s]}</button>
                  ))}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  )
}
