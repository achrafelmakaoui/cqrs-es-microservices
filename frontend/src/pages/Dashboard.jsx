import { useEffect, useState } from 'react'
import { Bar, BarChart, CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { api } from '../api'

const fmtTime = ms => new Date(ms).toLocaleTimeString('fr-FR')

export default function Dashboard() {
  const [windows, setWindows] = useState([])
  const [counts, setCounts] = useState({ customers: 0, products: 0, orders: 0 })
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([api.customers(), api.products(), api.orders()])
      .then(([c, p, o]) => setCounts({ customers: c.length, products: p.length, orders: o.length }))
      .catch(e => setError(e.message))
    const load = () => api.windows(60).then(w => { setWindows(w); setError('') }).catch(e => setError(e.message))
    load()
    const t = setInterval(load, 1000)
    return () => clearInterval(t)
  }, [])

  const data = windows.map(w => ({ time: fmtTime(w.windowStart), count: w.count, total: w.total }))
  const current = windows[windows.length - 1] || { count: 0, total: 0 }
  const lastMinute = windows.reduce((a, w) => ({ count: a.count + w.count, total: a.total + w.total }), { count: 0, total: 0 })

  return (
    <>
      <header className="page-header">
        <h2>Tableau de bord</h2>
        <p className="muted">Real-time Data Analytics · Kafka Streams · fenêtres de 5 secondes</p>
      </header>
      {error && <div className="alert">{error}</div>}
      <div className="stats">
        <div className="stat"><span>Clients</span><strong>{counts.customers}</strong></div>
        <div className="stat"><span>Produits</span><strong>{counts.products}</strong></div>
        <div className="stat"><span>Commandes</span><strong>{counts.orders}</strong></div>
        <div className="stat accent"><span>Fenêtre courante (5 s)</span><strong>{current.count} cmd · {current.total.toFixed(2)} MAD</strong></div>
        <div className="stat"><span>Dernière minute</span><strong>{lastMinute.count} cmd · {lastMinute.total.toFixed(2)} MAD</strong></div>
      </div>
      <div className="grid2">
        <div className="card">
          <h3>Nombre de commandes / 5 s</h3>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={data}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
              <XAxis dataKey="time" fontSize={11} />
              <YAxis allowDecimals={false} fontSize={11} />
              <Tooltip />
              <Bar dataKey="count" name="Commandes" fill="#4f46e5" radius={[4, 4, 0, 0]} isAnimationActive={false} />
            </BarChart>
          </ResponsiveContainer>
        </div>
        <div className="card">
          <h3>Total des commandes (MAD) / 5 s</h3>
          <ResponsiveContainer width="100%" height={280}>
            <LineChart data={data}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
              <XAxis dataKey="time" fontSize={11} />
              <YAxis fontSize={11} />
              <Tooltip />
              <Line dataKey="total" name="Total" stroke="#0d9488" strokeWidth={2} dot={false} isAnimationActive={false} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </>
  )
}
