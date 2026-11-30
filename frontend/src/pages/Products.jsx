import { useEffect, useState } from 'react'
import { api } from '../api'

const STATUSES = ['DISPONIBLE', 'RUPTURE', 'PRODUCTION', 'ABANDON']

export default function Products() {
  const [categories, setCategories] = useState([])
  const [products, setProducts] = useState([])
  const [cat, setCat] = useState({ name: '', description: '' })
  const [prod, setProd] = useState({ name: '', price: '', quantity: '', categoryId: '' })
  const [msg, setMsg] = useState(null)

  const load = () => Promise.all([api.categories(), api.products()])
    .then(([c, p]) => { setCategories(c); setProducts(p) })
    .catch(e => setMsg({ err: e.message }))
  useEffect(() => { load() }, [])

  const run = async (fn, ok) => {
    try { await fn(); setMsg({ ok }); setTimeout(load, 600) } catch (e) { setMsg({ err: e.message }) }
  }

  return (
    <>
      <header className="page-header">
        <h2>Inventaire</h2>
        <p className="muted">inventory-service · catégories et produits</p>
      </header>
      {msg?.ok && <div className="success">{msg.ok}</div>}
      {msg?.err && <div className="alert">{msg.err}</div>}
      <div className="grid-side">
        <div>
          <form className="card form" onSubmit={e => { e.preventDefault(); run(() => api.createCategory(cat), 'CreateCategoryCommand envoyée'); setCat({ name: '', description: '' }) }}>
            <h3>Nouvelle catégorie</h3>
            <label>Nom<input value={cat.name} onChange={e => setCat({ ...cat, name: e.target.value })} required /></label>
            <label>Description<input value={cat.description} onChange={e => setCat({ ...cat, description: e.target.value })} /></label>
            <button>Créer la catégorie</button>
          </form>
          <form className="card form" onSubmit={e => {
            e.preventDefault()
            run(() => api.createProduct({ ...prod, price: +prod.price, quantity: +prod.quantity }), 'CreateProductCommand envoyée')
            setProd({ name: '', price: '', quantity: '', categoryId: prod.categoryId })
          }}>
            <h3>Nouveau produit</h3>
            <label>Nom<input value={prod.name} onChange={e => setProd({ ...prod, name: e.target.value })} required /></label>
            <div className="row">
              <label>Prix<input type="number" step="0.01" value={prod.price} onChange={e => setProd({ ...prod, price: e.target.value })} required /></label>
              <label>Quantité<input type="number" value={prod.quantity} onChange={e => setProd({ ...prod, quantity: e.target.value })} required /></label>
            </div>
            <label>Catégorie
              <select value={prod.categoryId} onChange={e => setProd({ ...prod, categoryId: e.target.value })} required>
                <option value="">— choisir —</option>
                {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </label>
            <button>Créer le produit</button>
          </form>
        </div>
        <div>
          <div className="card">
            <h3>Catégories ({categories.length})</h3>
            <div className="chips">{categories.map(c => <span key={c.id} className="chip" title={c.description}>{c.name}</span>)}</div>
          </div>
          <div className="card">
            <h3>Produits ({products.length})</h3>
            <table>
              <thead><tr><th>Produit</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>État</th></tr></thead>
              <tbody>
                {products.map(p => (
                  <tr key={p.id}>
                    <td><strong>{p.name}</strong><div className="id">{p.id}</div></td>
                    <td>{p.categoryName}</td>
                    <td>{p.price.toFixed(2)} MAD</td>
                    <td>{p.quantity}</td>
                    <td>
                      <select className={`badge ${p.status}`} value={p.status}
                        onChange={e => run(() => api.productStatus(p.id, e.target.value), 'ChangeProductStatusCommand envoyée')}>
                        {STATUSES.map(s => <option key={s}>{s}</option>)}
                      </select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </>
  )
}
