export async function api(path, {method = 'GET', body, signal} = {}) {
    const headers = {}
    const token = sessionStorage.getItem('token')
    if (token) headers.Authorization = 'Bearer ' + token
    if (body) headers['Content-Type'] = 'application/json'

    const response = await fetch('/api/' + path, {method, headers, signal, body: JSON.stringify(body)})
    if (response.status === 204) return
    const data = await response.json().catch(() => null)
    if (!response.ok) {
        const error = new Error(data?.message || 'Не удалось выполнить запрос')
        error.status = response.status
        throw error
    }
    return data
}
