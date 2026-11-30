import { NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { auth } from './api'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Customers from './pages/Customers'
import Products from './pages/Products'
import Orders from './pages/Orders'
import EventStore from './pages/EventStore'

function Protected({ children }) {
  return auth.token ? children : <Navigate to="/login" replace />
}

function Layout({ children }) {
  const navigate = useNavigate()
  const user = auth.user
  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">
          <span className="logo">◆</span>
          <div>
            <strong>E-Commerce</strong>
            <small>CQRS · Event Sourcing</small>
          </div>
        </div>
        <nav>
          <NavLink to="/" end>Tableau de bord</NavLink>
          <NavLink to="/customers">Clients</NavLink>
          <NavLink to="/products">Inventaire</NavLink>
          <NavLink to="/orders">Commandes</NavLink>
          <NavLink to="/events">Event Store</NavLink>
        </nav>
        <div className="user">
          <div>
            <strong>{user?.username}</strong>
            <small>{user?.scope}</small>
          </div>
          <button className="ghost" onClick={() => { auth.logout(); navigate('/login') }}>Déconnexion</button>
        </div>
      </aside>
      <main className="content">{children}</main>
    </div>
  )
}

export default function App() {
  const page = el => <Protected><Layout>{el}</Layout></Protected>
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={page(<Dashboard />)} />
      <Route path="/customers" element={page(<Customers />)} />
      <Route path="/products" element={page(<Products />)} />
      <Route path="/orders" element={page(<Orders />)} />
      <Route path="/events" element={page(<EventStore />)} />
      <Route path="*" element={<Navigate to="/" />} />
    </Routes>
  )
}
