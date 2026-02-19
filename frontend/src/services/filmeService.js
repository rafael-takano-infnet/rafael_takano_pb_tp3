const API_URL = '/api/filmes'
const TIMEOUT_MS = 5000

async function request(url, options = {}) {
  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT_MS)

  try {
    const response = await fetch(url, {
      ...options,
      signal: controller.signal,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
    })

    if (!response.ok) {
      const body = await response.json().catch(() => null)
      const message = body?.message || body?.errors?.join(', ') || `Erro ${response.status}`
      throw { status: response.status, message }
    }

    if (response.status === 204) return null
    return await response.json()
  } catch (error) {
    if (error.name === 'AbortError') {
      throw { status: 0, message: 'Tempo limite da requisição excedido' }
    }
    if (error.status) throw error
    throw { status: 0, message: 'Erro de conexão com o servidor' }
  } finally {
    clearTimeout(timeoutId)
  }
}

export default {
  async findAll() {
    return request(API_URL)
  },

  async findById(id) {
    return request(`${API_URL}/${id}`)
  },

  async create(filme) {
    return request(API_URL, {
      method: 'POST',
      body: JSON.stringify(filme),
    })
  },

  async update(id, filme) {
    return request(`${API_URL}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(filme),
    })
  },

  async remove(id) {
    return request(`${API_URL}/${id}`, {
      method: 'DELETE',
    })
  },
}
