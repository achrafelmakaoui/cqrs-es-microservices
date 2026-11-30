import { useEffect, useState } from 'react'
import { api } from '../api'

const empty = { name: '', address: '', email: '', phone: '' }

export default function Customers() {
  const [customers, setCustomers] = useState([])
  const [form, setForm] = useState(empty)
  const [editId, setEditId] = useState(null)
  const [msg, setMsg] = useState(null)

  const load = () => api.customers().then(setCustomers).catch(e => setMsg({ err: e.message }))
  useEffect(() => { load() }, [])

  async function submit(e) {
    e.preventDefault()
    try {
      if (editId) await api.updateCustomer(editId, form)
      else await api.createCustomer(form)
      setMsg({ ok: editId ? 'UpdateCustomerCommand envoyée' : 'CreateCustomerCommand envoyée' })
      setForm(empty); setEditId(null)
      setTimeout(load, 600) // the projection is eventually consistent
    } catch (err) { setMsg({ err: err.message }) }
  }

  return (
    <>
      <header className="page-header">
        <h2>Clients</h2>
        <p className="muted">customer-service · commandes → Axon Server → projection MySQL</p>
      </header>
      <div className="grid-side">
        <form className="card form" onSubmit={submit}>
          <h3>{editId ? 'Modifier le client' : 'Nouveau client'}</h3>
          {['name', 'address', 'email', 'phone'].map(f => (
            <label key={f}>{{ name: 'Nom', address: 'Adresse', email: 'Email', phone: 'Téléphone' }[f]}
              <input value={form[f]} onChange={e => setForm({ ...form, [f]: e.target.value })} required={f !== 'phone'} />
            </label>
          ))}
          {msg?.ok && <div className="success">{msg.ok}</div>}
          {msg?.err && <div className="alert">{msg.err}</div>}
          <div className="row">
            <button>{editId ? 'Mettre à jour' : 'Créer'}</button>
            {editId && <button type="button" className="ghost" onClick={() => { setEditId(null); setForm(empty) }}>Annuler</button>}
          </div>
        </form>
        <div className="card">
          <h3>Liste des clients ({customers.length})</h3>
          <table>
            <thead><tr><th>Nom</th><th>Adresse</th><th>Email</th><th>Téléphone</th><th></th></tr></thead>
            <tbody>
              {customers.map(c => (
                <tr key={c.id}>
                  <td><strong>{c.name}</strong><div className="id">{c.id}</div></td>
                  <td>{c.address}</td><td>{c.email}</td><td>{c.phone}</td>
                  <td><button className="small ghost" onClick={() => { setEditId(c.id); setForm({ name: c.name, address: c.address, email: c.email, phone: c.phone }) }}>Modifier</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  )
}
