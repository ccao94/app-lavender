const URL = '/api/transport-modes'

// Error thrown when the API answers with an error (ErrorResponse: status, message, errors).
export class ApiError extends Error {
  constructor(message, details = []) {
    super(message)
    this.details = details
  }
}

async function request(path, options) {
  let response
  try {
    response = await fetch(`${URL}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    })
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running?')
  }

  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new ApiError(body?.message ?? `Error ${response.status}`, body?.errors ?? [])
  }
  return response.json()
}

export const listTransportModes = () => request('')

export const getTransportMode = (id) => request(`/${id}`)

export const createTransportMode = (data) =>
  request('', { method: 'POST', body: JSON.stringify(data) })

export const updateTransportMode = (id, data) =>
  request(`/${id}`, { method: 'PUT', body: JSON.stringify(data) })
