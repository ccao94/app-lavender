import './App.css'
import TransportModes from './pages/TransportModes'

function App() {
  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">
          <span className="logo">S</span>
          <div>
            <strong>Solvana</strong>
            <small>Command Center</small>
          </div>
        </div>
        <nav>
          <a className="active" href="/">
            Manage Data
          </a>
        </nav>
      </aside>

      <main className="content">
        <p className="breadcrumb">Manage Data / Transport modes</p>
        <TransportModes />
      </main>
    </div>
  )
}

export default App
