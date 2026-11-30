import { useEffect, useState } from 'react'
import { api } from '../api'

// Shows the event stream of an aggregate, read directly from Axon Server (Event Sourcing)
export default function EventStore() {
  const [aggregates, setAggregates] = useState([])
  const [selected, setSelected] = useState(null)
  const [events, setEvents] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([api.customers(), api.products(), api.orders()]).then(([c, p, o]) => setAggregates([
      ...c.map(x => ({ type: 'Customer', id: x.id, label: x.name, fetch: api.customerEvents })),
      ...p.map(x => ({ type: 'Product', id: x.id, label: x.name, fetch: api.productEvents })),
      ...o.map(x => ({ type: 'Order', id: x.id, label: `${x.id.slice(0, 8)} · ${x.total.toFixed(2)} MAD`, fetch: api.orderEvents })),
    ])).catch(e => setError(e.message))
  }, [])

  async function open(a) {
    setSelected(a)
    try { setEvents(await a.fetch(a.id)) } catch (e) { setError(e.message) }
  }

  return (
    <>
      <header className="page-header">
        <h2>Event Store</h2>
        <p className="muted">Relecture des événements d'un agrégat depuis Axon Server</p>
      </header>
      {error && <div className="alert">{error}</div>}
      <div className="grid-side">
        <div className="card list">
          <h3>Agrégats</h3>
          {aggregates.map(a => (
            <button key={a.id} className={`agg ${selected?.id === a.id ? 'active' : ''}`} onClick={() => open(a)}>
              <span className={`tag ${a.type}`}>{a.type}</span> {a.label}
            </button>
          ))}
        </div>
        <div className="card">
          <h3>{selected ? `Événements de ${selected.type} ${selected.label}` : 'Sélectionnez un agrégat'}</h3>
          <ol className="timeline">
            {events.map((e, i) => (
              <li key={i}>
                <span className="seq">#{i}</span>
                <pre>{JSON.stringify(e, null, 2)}</pre>
              </li>
            ))}
          </ol>
        </div>
      </div>
    </>
  )
}
