import { Navigate, NavLink, Route, Routes } from 'react-router-dom'
import './App.css'
import AttributesPage from './pages/AttributesPage'
import CategoriesPage from './pages/CategoriesPage'
import DictionariesPage from './pages/DictionariesPage'
import ProductsPage from './pages/ProductsPage'


function App() {
  return (
    <div className="app">
      <aside className="sidebar">
        <div className="sidebar__brand">Product Catalog</div>

        <nav className="sidebar__nav">
          <NavLink to="/products" className="sidebar__link">
            Products
          </NavLink>
          <NavLink to="/categories" className="sidebar__link">
            Categories
          </NavLink>
          <NavLink to="/attributes" className="sidebar__link">
            Attributes
          </NavLink>
          <NavLink to="/dictionaries" className="sidebar__link">
            Dictionaries
          </NavLink>
        </nav>
      </aside>

      <main className="main">
        <header className="topbar">
          <span>Catalog management</span>
        </header>

        <section className="content">
          <Routes>
            <Route path="/" element={<Navigate to="/products" replace />} />
            <Route path="/products" element={<ProductsPage />} />
            <Route path="/categories" element={<CategoriesPage />} />
            <Route path="/attributes" element={<AttributesPage />} />
            <Route path="/dictionaries" element={<DictionariesPage />} />
            <Route path="*" element={<Navigate to="/products" replace />} />
          </Routes>
        </section>
      </main>
    </div>
  )
}

export default App