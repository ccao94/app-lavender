import { useEffect, useState } from 'react'
import {
  createTransportMode,
  listTransportModes,
  updateTransportMode,
} from '../api/transportModes'

// Values of the TransportType enum of the backend, with a readable label.
const TYPES = {
  REFRIGERATED_TRUCK: 'Refrigerated truck',
  AIR_FREIGHT: 'Air freight',
  STANDARD_TRUCK: 'Standard truck',
  COURIER: 'Courier',
}

const EMPTY_FORM = { transportType: '', coldChain: false }

export default function TransportModes() {
  const [modes, setModes] = useState([])
  const [loading, setLoading] = useState(true)
  const [editingId, setEditingId] = useState(null) // null = creation
  const [form, setForm] = useState(null) // null = form hidden
  const [message, setMessage] = useState(null) // { type: 'success' | 'error', text, details }

  async function load() {
    try {
      setModes(await listTransportModes())
    } catch (error) {
      setMessage({ type: 'error', text: error.message, details: error.details })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  function openCreate() {
    setEditingId(null)
    setForm(EMPTY_FORM)
    setMessage(null)
  }

  function openEdit(mode) {
    setEditingId(mode.id)
    setForm({ transportType: mode.transportType, coldChain: mode.coldChain })
    setMessage(null)
  }

  function closeForm() {
    setForm(null)
    setEditingId(null)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    try {
      if (editingId === null) {
        await createTransportMode(form)
      } else {
        await updateTransportMode(editingId, form)
      }
      setMessage({ type: 'success', text: 'Changes saved successfully.' })
      closeForm()
      await load()
    } catch (error) {
      setMessage({ type: 'error', text: error.message, details: error.details })
    }
  }

  return (
    <section>
      <header className="page-header">
        <div>
          <h1>Transport modes</h1>
          <p className="subtitle">Ways to transport a shipment.</p>
        </div>
        <button className="btn primary" onClick={openCreate}>
          + New record
        </button>
      </header>

      {message && (
        <div className={`alert ${message.type}`}>
          <strong>{message.text}</strong>
          {message.details?.length > 0 && (
            <ul>
              {message.details.map((detail) => (
                <li key={detail}>{detail}</li>
              ))}
            </ul>
          )}
        </div>
      )}

      {form && (
        <form className="card form" onSubmit={handleSubmit}>
          <h2>{editingId === null ? 'New transport mode' : `Edit transport mode #${editingId}`}</h2>

          <label>
            Type *
            <select
              value={form.transportType}
              onChange={(e) => setForm({ ...form, transportType: e.target.value })}
            >
              <option value="">Select a type</option>
              {Object.entries(TYPES).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>
          </label>

          <label className="checkbox">
            <input
              type="checkbox"
              checked={form.coldChain}
              onChange={(e) => setForm({ ...form, coldChain: e.target.checked })}
            />
            Keeps the cold chain
          </label>

          <div className="actions">
            <button type="button" className="btn" onClick={closeForm}>
              Cancel
            </button>
            <button type="submit" className="btn primary">
              Save changes
            </button>
          </div>
        </form>
      )}

      <div className="card">
        {loading ? (
          <p className="empty">Loading...</p>
        ) : modes.length === 0 ? (
          <p className="empty">No transport mode yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Type</th>
                <th>Cold chain</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {modes.map((mode) => (
                <tr key={mode.id}>
                  <td>{mode.id}</td>
                  <td>{TYPES[mode.transportType] ?? mode.transportType}</td>
                  <td>
                    <span className={`badge ${mode.coldChain ? 'ok' : 'off'}`}>
                      {mode.coldChain ? 'Yes' : 'No'}
                    </span>
                  </td>
                  <td>
                    <button className="btn small" onClick={() => openEdit(mode)}>
                      Edit
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </section>
  )
}
